package com.program.pawntoking.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.domain.ai.ChessBot
import com.program.pawntoking.domain.engine.ChessGameEngine
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.Piece
import com.program.pawntoking.domain.model.PieceColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChessViewModel(private val repository: GameRepository) : ViewModel() {
    private val gameEngine = ChessGameEngine()
    private val chessBot = ChessBot(gameEngine)
    
    private val _boardState = mutableStateOf(getMapFromBoard(gameEngine.board))
    val boardState: State<Map<Int, Piece?>> = _boardState

    private val _currentFen = mutableStateOf(gameEngine.toFen())
    val currentFen: State<String> = _currentFen

    fun loadLevel(levelId: String) {
        viewModelScope.launch {
            val level = repository.getLevelById(levelId)
            level?.let {
                gameEngine.resetGame(it.initialFen)
                updateUI()
                checkBotMove()
            }
        }
    }

    fun onMoveMade(move: Move) {
        val legalMoves = gameEngine.getLegalMoves(move.fromSquare)
        if (legalMoves.any { it.toSquare == move.toSquare }) {
            gameEngine.makeMove(move)
            updateUI()
            checkBotMove()
        }
    }

    private fun checkBotMove() {
        if (gameEngine.currentTurn == PieceColor.BLACK) {
            viewModelScope.launch {
                delay(500)
                try {
                    val bestMove = chessBot.calculateBestMove(depth = 3).await()
                    gameEngine.makeMove(bestMove)
                    updateUI()
                } catch (e: Exception) {
                    android.util.Log.e("ChessViewModel", "Bot move failed", e)
                }
            }
        }
    }

    private fun updateUI() {
        _boardState.value = getMapFromBoard(gameEngine.board)
        _currentFen.value = gameEngine.toFen()
    }

    private fun getMapFromBoard(board: Array<Piece?>): Map<Int, Piece?> {
        return board.mapIndexed { index, piece -> index to piece }.toMap()
    }
}
