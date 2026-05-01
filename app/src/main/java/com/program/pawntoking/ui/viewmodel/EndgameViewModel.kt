package com.program.pawntoking.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.remote.EndgamePositionDTO
import com.program.pawntoking.domain.ai.Evaluation
import com.program.pawntoking.domain.engine.ChessGameEngine
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.Piece
import com.program.pawntoking.domain.model.PieceColor
import com.program.pawntoking.domain.model.PieceType
import com.program.pawntoking.ui.components.ChessArrow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.program.pawntoking.data.local.datastore.BoardTheme
import com.program.pawntoking.data.local.datastore.MoveMethod
import com.program.pawntoking.data.local.datastore.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class EndgameViewModel(
    private val repository: GameRepository,
    private val settingsManager: SettingsManager
) : ViewModel() {
    private val gameEngine = ChessGameEngine()

    val moveMethod: StateFlow<MoveMethod> = settingsManager.moveMethod
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MoveMethod.DRAG)

    val boardTheme: StateFlow<BoardTheme> = settingsManager.boardTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BoardTheme.GREEN)

    private val _boardState = mutableStateOf<Map<Int, Piece?>>(emptyMap())
    val boardState: State<Map<Int, Piece?>> = _boardState

    private val _feedbackMessage = mutableStateOf<String?>(null)
    val feedbackMessage: State<String?> = _feedbackMessage

    private val _introMessage = mutableStateOf<String?>(null)
    val introMessage: State<String?> = _introMessage

    private val _currentEvaluation = mutableStateOf<String>("0.0")
    val currentEvaluation: State<String> = _currentEvaluation

    private val _isFlipped = mutableStateOf(false)
    val isFlipped: State<Boolean> = _isFlipped

    private val _arrows = mutableStateOf<List<ChessArrow>>(emptyList())
    val arrows: State<List<ChessArrow>> = _arrows

    private var allPositions: List<EndgamePositionDTO> = emptyList()
    private var currentIndex = 0
    private var userColor = PieceColor.WHITE

    fun loadEndgameSubsection(subsectionId: String) {
        viewModelScope.launch {
            val config = repository.getEndgameConfig()
            val subsection = config?.subsections?.find { it.id == subsectionId }
            if (subsection != null) {
                allPositions = repository.getEndgamePositions(subsection.file).shuffled()
                currentIndex = 0
                loadCurrentPosition()
            }
        }
    }

    private fun loadCurrentPosition() {
        if (allPositions.isEmpty()) return
        val pos = allPositions[currentIndex]
        gameEngine.resetGame(pos.fen)
        userColor = if (gameEngine.currentTurn == PieceColor.WHITE) PieceColor.WHITE else PieceColor.BLACK
        _isFlipped.value = userColor == PieceColor.BLACK
        _arrows.value = emptyList()
        
        val whitePlayer = pos.white ?: "Nepoznat"
        val blackPlayer = pos.black ?: "Nepoznat"
        val userName = if (userColor == PieceColor.WHITE) whitePlayer else blackPlayer
        val opponentSide = if (userColor == PieceColor.WHITE) "crnog" else "belog"
        
        _introMessage.value = "Pozicija iz partije $whitePlayer protiv $blackPlayer. Igraš kao $userName i treba da pobediš $opponentSide."
        _boardState.value = getMapFromBoard(gameEngine.board)
        _feedbackMessage.value = "Na potezu si."
        updateEvaluation()
    }

    fun onMoveMade(move: Move) {
        val legalMoves = gameEngine.getLegalMoves(move.fromSquare)
        if (legalMoves.any { it.toSquare == move.toSquare }) {
            _arrows.value = emptyList()
            
            viewModelScope.launch {
                val preMoveFen = gameEngine.toFen()
                val preMoveBestMoveLan = repository.getBestMove(preMoveFen)
                val preMoveEval = repository.getEvaluation(preMoveFen)
                
                gameEngine.makeMove(move)
                _boardState.value = getMapFromBoard(gameEngine.board)
                
                val postMoveEval = repository.getEvaluation(gameEngine.toFen())
                val userMoveLan = indexToSquare(move.fromSquare) + indexToSquare(move.toSquare)
                
                if (preMoveBestMoveLan != null && !userMoveLan.startsWith(preMoveBestMoveLan.substring(0, 4))) {
                    showBestMoveFeedback(preMoveBestMoveLan, preMoveEval, postMoveEval)
                } else {
                    checkUserBlunder(preMoveEval, postMoveEval)
                }

                if (!checkGameEnd()) {
                    delay(500)
                    makeEngineMove()
                }
            }
        } else {
            _feedbackMessage.value = "Nevaljan potez."
        }
    }

    private fun showBestMoveFeedback(bestMoveLan: String, oldEval: Evaluation?, newEval: Evaluation?) {
        val from = squareToIndex(bestMoveLan.substring(0, 2))
        val to = squareToIndex(bestMoveLan.substring(2, 4))
        _arrows.value = listOf(ChessArrow(from, to, Color.Green))
        
        val sanMove = lanToSan(bestMoveLan)
        var msg = "Bolji potez je bio $sanMove."
        
        if (oldEval != null && newEval != null) {
            val diff = if (userColor == PieceColor.WHITE) oldEval.value - newEval.value else newEval.value - oldEval.value
            if (diff > 200) {
                msg += " Sada si izgubio prednost."
            } else {
                msg += " I dalje si u dobijenoj poziciji."
            }
        }
        _feedbackMessage.value = msg
    }

    private fun lanToSan(lan: String): String {
        val from = squareToIndex(lan.substring(0, 2))
        val piece = gameEngine.board[from] ?: return lan
        val pieceLetter = when (piece.type) {
            PieceType.PAWN -> ""
            PieceType.KNIGHT -> "S"
            PieceType.BISHOP -> "L"
            PieceType.ROOK -> "T"
            PieceType.QUEEN -> "D"
            PieceType.KING -> "K"
        }
        return pieceLetter + lan.substring(2, 4)
    }

    private suspend fun makeEngineMove() {
        val bestMoveLan = repository.getBestMove(gameEngine.toFen())
        if (bestMoveLan != null) {
            val from = squareToIndex(bestMoveLan.substring(0, 2))
            val to = squareToIndex(bestMoveLan.substring(2, 4))
            val promo = if (bestMoveLan.length > 4) {
                when (bestMoveLan[4]) {
                    'q' -> PieceType.QUEEN
                    'r' -> PieceType.ROOK
                    'b' -> PieceType.BISHOP
                    'n' -> PieceType.KNIGHT
                    else -> null
                }
            } else null
            
            gameEngine.makeMove(Move(from, to, promo))
            _boardState.value = getMapFromBoard(gameEngine.board)
            updateEvaluation()
            checkGameEnd()
        }
    }

    private fun checkUserBlunder(oldEval: Evaluation?, newEval: Evaluation?) {
        if (oldEval == null || newEval == null) return
        val threshold = 200
        val diff = if (userColor == PieceColor.WHITE) oldEval.value - newEval.value else newEval.value - oldEval.value

        if (diff > threshold) {
            _feedbackMessage.value = "Grub previd! Razmisli ponovo."
        } else {
            _feedbackMessage.value = null
        }
        updateEvaluation(newEval)
    }

    private fun updateEvaluation() {
        viewModelScope.launch {
            val eval = repository.getEvaluation(gameEngine.toFen())
            updateEvaluation(eval)
        }
    }

    private fun updateEvaluation(eval: Evaluation?) {
        if (eval == null) return
        val text = if (eval.type == "mate") "M${eval.value}" else String.format("%.1f", eval.value / 100.0)
        _currentEvaluation.value = text
    }

    private fun checkGameEnd(): Boolean {
        if (gameEngine.isCheckmate()) {
            _feedbackMessage.value = "BRAVO! Matirao si Stockfish-a!"
            viewModelScope.launch {
                repository.addPoints(50)
                delay(2000)
                nextPosition()
            }
            return true
        } else if (gameEngine.isStalemate() || gameEngine.halfMoveClock >= 100) {
            _feedbackMessage.value = "Nerešeno. Pokušaj ponovo."
            return true
        }
        return false
    }

    fun nextPosition() {
        currentIndex = (currentIndex + 1) % allPositions.size
        loadCurrentPosition()
    }

    fun undoMove() {
        loadCurrentPosition()
    }

    private fun getMapFromBoard(board: Array<Piece?>): Map<Int, Piece?> {
        return board.mapIndexed { index, piece -> index to piece }.toMap()
    }

    private fun squareToIndex(square: String): Int {
        val file = square[0] - 'a'
        val rank = 8 - (square[1] - '0')
        return rank * 8 + file
    }

    private fun indexToSquare(index: Int): String {
        val file = 'a' + (index % 8)
        val rank = 8 - (index / 8)
        return "$file$rank"
    }
}
