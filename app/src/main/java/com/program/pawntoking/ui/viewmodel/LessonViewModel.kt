package com.program.pawntoking.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.entities.LessonEntity
import com.program.pawntoking.domain.LessonNodeDTO
import com.program.pawntoking.domain.LessonStateManager
import com.program.pawntoking.domain.LessonTreeDTO
import com.program.pawntoking.domain.MoveResult
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.Piece
import com.program.pawntoking.domain.engine.ChessGameEngine
import com.program.pawntoking.domain.model.PieceType
import com.program.pawntoking.domain.model.PracticePosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

class LessonViewModel(private val repository: GameRepository) : ViewModel() {
    private val stateManager = LessonStateManager()
    private val gameEngine = ChessGameEngine()
    private val json = Json { ignoreUnknownKeys = true }

    private val _boardState = mutableStateOf<Map<Int, Piece?>>(emptyMap())
    val boardState: State<Map<Int, Piece?>> = _boardState

    private val _currentFen = mutableStateOf(gameEngine.toFen())
    val currentFen: State<String> = _currentFen

    private val _feedbackMessage = mutableStateOf<String?>(null)
    val feedbackMessage: State<String?> = _feedbackMessage

    private val _lessonTitle = mutableStateOf("Lekcija")
    val lessonTitle: State<String> = _lessonTitle

    private val _lessonContent = mutableStateOf<String?>(null)
    val lessonContent: State<String?> = _lessonContent

    private var currentLesson: LessonEntity? = null

    fun loadLesson(lessonId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val lesson = repository.getLessonById(lessonId)
                if (lesson == null) {
                    withContext(Dispatchers.Main) {
                        _feedbackMessage.value = "Lekcija nije pronađena."
                    }
                    return@launch
                }

                currentLesson = lesson
                
                withContext(Dispatchers.Main) {
                    _lessonTitle.value = lesson.title
                    _lessonContent.value = lesson.content
                    
                    if (lesson.type == "PRACTICE") {
                        loadPracticeLesson(lesson)
                    } else {
                        loadStandardLesson(lesson)
                    }
                }
            } catch (e: Exception) {
                Log.e("LessonVM", "Error loading lesson", e)
                withContext(Dispatchers.Main) {
                    _feedbackMessage.value = "Greška pri učitavanju lekcije."
                }
            }
        }
    }

    private suspend fun loadStandardLesson(lesson: LessonEntity) {
        try {
            val lessonFileName = "${lesson.id}.json"
            val inputStream = repository.getContext().assets.open(lessonFileName)
            val reader = InputStreamReader(inputStream)
            val jsonString = reader.readText()
            val tree = json.decodeFromString<LessonTreeDTO>(jsonString)
            
            withContext(Dispatchers.Main) {
                stateManager.loadLesson(tree)
                updateUIState()
            }
        } catch (e: Exception) {
            Log.e("LessonVM", "Theory/Exercise JSON not found, using initialFen if available")
            withContext(Dispatchers.Main) {
                lesson.initialFen?.let {
                    gameEngine.resetGame(it)
                    _boardState.value = getMapFromBoard(gameEngine.board)
                    _currentFen.value = gameEngine.toFen()
                }
            }
        }
    }

    private fun loadPracticeLesson(lesson: LessonEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val fenToUse = if (lesson.initialFen == "random_kqk") {
                getRandomKqkFen()
            } else {
                lesson.initialFen ?: "8/8/8/8/8/8/8/8 w - - 0 1"
            }

            withContext(Dispatchers.Main) {
                gameEngine.resetGame(fenToUse)
                _boardState.value = getMapFromBoard(gameEngine.board)
                _currentFen.value = gameEngine.toFen()
                _feedbackMessage.value = "Srećno! Na potezu si."
            }
        }
    }

    private fun getRandomKqkFen(): String {
        return try {
            val inputStream = repository.getContext().assets.open("kqk_practice_positions.json")
            val reader = InputStreamReader(inputStream)
            val jsonString = reader.readText()
            val positions = json.decodeFromString<List<PracticePosition>>(jsonString)
            positions.random().fen
        } catch (e: Exception) {
            Log.e("LessonVM", "Error loading practice positions", e)
            "8/8/8/3k4/8/8/8/4Q2K w - - 0 1" // Fallback
        }
    }

    fun onMoveMade(move: Move) {
        val lesson = currentLesson ?: return

        if (lesson.type == "PRACTICE") {
            handlePracticeMove(move)
        } else {
            handleStandardMove(move)
        }
    }

    private fun handleStandardMove(move: Move) {
        val lanMove = stateManager.moveToLan(move)
        val result = stateManager.processUserMove(lanMove)

        when (result) {
            is MoveResult.Success -> {
                _feedbackMessage.value = null
                gameEngine.makeMove(move)
                _boardState.value = getMapFromBoard(gameEngine.board)
                _currentFen.value = gameEngine.toFen()

                if (result.engineResponse != null) {
                    viewModelScope.launch {
                        delay(500)
                        val engineMove = stateManager.lanToMove(result.engineResponse)
                        if (engineMove != null) {
                            gameEngine.makeMove(engineMove)
                            _boardState.value = getMapFromBoard(gameEngine.board)
                            _currentFen.value = gameEngine.toFen()
                            checkGameEnd()
                        }
                    }
                } else {
                    checkGameEnd()
                }
            }
            is MoveResult.Mistake -> {
                _feedbackMessage.value = result.message
            }
            is MoveResult.Invalid -> {
                if (stateManager.getCurrentNode() == null) {
                    // Try to make the move directly if no state tree is present (simple exercise)
                    val legalMoves = gameEngine.getLegalMoves(move.fromSquare)
                    if (legalMoves.any { it.toSquare == move.toSquare }) {
                        gameEngine.makeMove(move)
                        _boardState.value = getMapFromBoard(gameEngine.board)
                        _currentFen.value = gameEngine.toFen()
                        _feedbackMessage.value = null
                        checkGameEnd()
                    } else {
                        _feedbackMessage.value = "Nevaljan potez."
                    }
                } else {
                    _feedbackMessage.value = "Taj potez nije deo ove lekcije."
                }
            }
        }
    }

    private fun handlePracticeMove(move: Move) {
        val legalMoves = gameEngine.getLegalMoves(move.fromSquare)
        if (legalMoves.any { it.toSquare == move.toSquare }) {
            gameEngine.makeMove(move)
            _boardState.value = getMapFromBoard(gameEngine.board)
            _currentFen.value = gameEngine.toFen()
            _feedbackMessage.value = null

            val isOver = checkGameEnd()
            if (!isOver) {
                // Engine's turn
                viewModelScope.launch(Dispatchers.IO) {
                    delay(500)
                    val bestMoveLan = repository.getBestMove(gameEngine.toFen())
                    withContext(Dispatchers.Main) {
                        if (bestMoveLan != null) {
                            val engineMove = stateManager.lanToMove(bestMoveLan)
                            if (engineMove != null) {
                                gameEngine.makeMove(engineMove)
                                _boardState.value = getMapFromBoard(gameEngine.board)
                                _currentFen.value = gameEngine.toFen()
                                checkGameEnd()
                            }
                        }
                    }
                }
            }
        } else {
            _feedbackMessage.value = "Nevaljan potez."
        }
    }

    private fun checkGameEnd(): Boolean {
        if (gameEngine.isCheckmate()) {
            _feedbackMessage.value = "BRAVO! Mat! Završio si vežbu."
            return true
        } else if (gameEngine.isStalemate()) {
            _feedbackMessage.value = "PAT! Pozicija je nerešena. Pokušaj ponovo."
            return true
        }
        return false
    }

    fun restartLesson() {
        val lesson = currentLesson ?: return
        if (lesson.type == "PRACTICE") {
            loadPracticeLesson(lesson)
        } else {
            stateManager.resetLesson()
            _feedbackMessage.value = null
            updateUIState()
        }
    }

    private fun updateUIState() {
        val currentNode = stateManager.getCurrentNode()
        if (currentNode != null) {
            gameEngine.resetGame(currentNode.fen)
        } else {
            currentLesson?.initialFen?.let { 
                if (it != "random_kqk") gameEngine.resetGame(it)
            }
        }
        _boardState.value = getMapFromBoard(gameEngine.board)
        _currentFen.value = gameEngine.toFen()
    }

    private fun getMapFromBoard(board: Array<Piece?>): Map<Int, Piece?> {
        return board.mapIndexed { index, piece -> index to piece }.toMap()
    }
}
