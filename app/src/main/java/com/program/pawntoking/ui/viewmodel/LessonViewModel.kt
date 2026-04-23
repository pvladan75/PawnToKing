package com.program.pawntoking.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.domain.LessonNodeDTO
import com.program.pawntoking.domain.LessonStateManager
import com.program.pawntoking.domain.LessonTreeDTO
import com.program.pawntoking.domain.MoveResult
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.Piece
import com.program.pawntoking.domain.engine.ChessGameEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

class LessonViewModel(private val context: Context) : ViewModel() {
    private val stateManager = LessonStateManager()
    private val gameEngine = ChessGameEngine()
    private val json = Json { ignoreUnknownKeys = true }

    private val _boardState = mutableStateOf<Map<Int, Piece?>>(emptyMap())
    val boardState: State<Map<Int, Piece?>> = _boardState

    private val _currentFen = mutableStateOf(gameEngine.toFen())
    val currentFen: State<String> = _currentFen

    private val _feedbackMessage = mutableStateOf<String?>(null)
    val feedbackMessage: State<String?> = _feedbackMessage

    private val _engineResponseMove = mutableStateOf<Move?>(null)
    val engineResponseMove: State<Move?> = _engineResponseMove

    fun loadLesson(lessonFileName: String) {
        android.util.Log.e("LessonVM", "REQUEST_LOAD_LESSON: $lessonFileName")
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val inputStream = context.assets.open(lessonFileName)
                val reader = InputStreamReader(inputStream)
                val jsonString = reader.readText()
                android.util.Log.e("LessonVM", "JSON length: ${jsonString.length}")
                val tree = json.decodeFromString<LessonTreeDTO>(jsonString)
                
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    android.util.Log.e("LessonVM", "Tree decoded, nodes: ${tree.nodes.size}")
                    stateManager.loadLesson(tree)
                    updateUIState()
                }
            } catch (e: Exception) {
                android.util.Log.e("LessonVM", "Error loading lesson", e)
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    _feedbackMessage.value = "Greška pri učitavanju lekcije: ${e.message}"
                }
            }
        }
    }

    fun onMoveMade(move: Move) {
        val lanMove = stateManager.moveToLan(move)
        android.util.Log.d("LessonVM", "User made move: $lanMove")
        val result = stateManager.processUserMove(lanMove)

        when (result) {
            is MoveResult.Success -> {
                android.util.Log.i("LessonVM", "Move Success. Next state FEN: ${result.nextNode.fen}")
                _feedbackMessage.value = null
                gameEngine.makeMove(move)
                _boardState.value = getMapFromBoard(gameEngine.board)
                _currentFen.value = gameEngine.toFen()

                if (result.engineResponse != null) {
                    android.util.Log.d("LessonVM", "Engine response scheduled: ${result.engineResponse}")
                    viewModelScope.launch {
                        delay(500)
                        val engineMove = stateManager.lanToMove(result.engineResponse)
                        if (engineMove != null) {
                            gameEngine.makeMove(engineMove)
                            _boardState.value = getMapFromBoard(gameEngine.board)
                            _currentFen.value = gameEngine.toFen()
                        }
                    }
                }
            }
            is MoveResult.Mistake -> {
                android.util.Log.w("LessonVM", "Move Mistake: ${result.message}")
                _feedbackMessage.value = result.message
                updateUIState()
            }
            is MoveResult.Invalid -> {
                android.util.Log.w("LessonVM", "Move Invalid in this state")
                _feedbackMessage.value = "Taj potez nije deo ove lekcije."
                updateUIState()
            }
        }
    }

    fun restartLesson() {
        android.util.Log.d("LessonVM", "Restarting lesson")
        stateManager.resetLesson()
        _feedbackMessage.value = null
        updateUIState()
    }

    private fun updateUIState() {
        val currentNode = stateManager.getCurrentNode()
        android.util.Log.e("LessonVM", "UI_UPDATE. Node_Found: ${currentNode != null}, FEN: ${currentNode?.fen}")
        currentNode?.let {
            gameEngine.resetGame(it.fen)
            _boardState.value = getMapFromBoard(gameEngine.board)
            _currentFen.value = gameEngine.toFen()
        }
    }

    private fun getMapFromBoard(board: Array<Piece?>): Map<Int, Piece?> {
        return board.mapIndexed { index, piece -> index to piece }.toMap()
    }
}
