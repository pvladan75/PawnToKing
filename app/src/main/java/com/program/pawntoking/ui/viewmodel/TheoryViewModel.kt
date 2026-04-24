package com.program.pawntoking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.entities.LessonEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

import com.program.pawntoking.domain.engine.ChessGameEngine
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.Piece
import kotlinx.coroutines.flow.asStateFlow

import androidx.compose.ui.graphics.Color
import com.program.pawntoking.ui.components.ChessArrow

class TheoryViewModel(private val repository: GameRepository) : ViewModel() {

    private val _lesson = MutableStateFlow<LessonEntity?>(null)
    val lesson: StateFlow<LessonEntity?> = _lesson

    private val _boardState = MutableStateFlow<Map<Int, Piece?>>(emptyMap())
    val boardState = _boardState.asStateFlow()

    private val _arrows = MutableStateFlow<List<ChessArrow>>(emptyList())
    val arrows = _arrows.asStateFlow()

    private val _currentText = MutableStateFlow("")
    val currentText = _currentText.asStateFlow()

    private var engine = ChessGameEngine()
    private var exampleMovesList = listOf<String>()
    private var textSegments = listOf<String>()
    private var currentMoveIndex = -1 // -1 je početak

    fun loadLesson(lessonId: String) {
        viewModelScope.launch {
            val fetchedLesson = repository.getLessonById(lessonId)
            _lesson.value = fetchedLesson
            
            fetchedLesson?.let {
                val fen = it.initialFen ?: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
                engine.resetGame(fen)
                _boardState.value = getMapFromBoard(engine.board)
                exampleMovesList = it.exampleMoves?.split(",")?.filter { m -> m.isNotEmpty() } ?: emptyList()
                
                // Delimo tekst na segmente
                textSegments = it.content?.split("[STEP]")?.map { s -> s.trim() } ?: listOf("Nema opisa.")
                
                currentMoveIndex = -1
                updateState()
            }
        }
    }

    fun nextMove() {
        if (currentMoveIndex < exampleMovesList.size - 1) {
            currentMoveIndex++
            val moveStr = exampleMovesList[currentMoveIndex]
            engine.makeMove(Move.fromChessCoords(moveStr))
            _boardState.value = getMapFromBoard(engine.board)
            updateState()
        }
    }

    fun previousMove() {
        if (currentMoveIndex >= 0) {
            val initialFen = _lesson.value?.initialFen ?: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
            engine.resetGame(initialFen)
            
            currentMoveIndex--
            for (i in 0..currentMoveIndex) {
                engine.makeMove(Move.fromChessCoords(exampleMovesList[i]))
            }
            
            _boardState.value = getMapFromBoard(engine.board)
            updateState()
        }
    }

    private fun updateState() {
        val textIdx = currentMoveIndex + 1
        val rawText = if (textIdx in textSegments.indices) textSegments[textIdx] else ""
        
        // Prvo vadimo strelice iz sirovog teksta
        updateArrows(rawText)
        
        // Zatim čistimo tekst od [%draw ...] oznaka za prikaz u UI
        val cleanText = rawText.replace("\\[%draw arrow,[a-h][1-8],[a-h][1-8],\\w+\\]".toRegex(), "").trim()
        _currentText.value = cleanText
    }

    private fun updateArrows(text: String) {
        val parsedArrows = mutableListOf<ChessArrow>()
        val regex = "\\[%draw arrow,([a-h][1-8]),([a-h][1-8]),(\\w+)\\]".toRegex()
        regex.findAll(text).forEach { match ->
            val fromStr = match.groupValues[1]
            val toStr = match.groupValues[2]
            val colorStr = match.groupValues[3]
            
            val fromIdx = fromChessCoordsToIndex(fromStr)
            val toIdx = fromChessCoordsToIndex(toStr)
            val color = when(colorStr.lowercase()) {
                "green" -> Color(0xAA4CAF50)
                "red" -> Color(0xAAF44336)
                "blue" -> Color(0xAA2196F3)
                else -> Color.Yellow
            }
            
            if (fromIdx != -1 && toIdx != -1) {
                parsedArrows.add(ChessArrow(fromIdx, toIdx, color))
            }
        }
        _arrows.value = parsedArrows
    }

    private fun fromChessCoordsToIndex(coords: String): Int {
        if (coords.length != 2) return -1
        val file = coords[0] - 'a'
        val rank = coords[1].digitToInt()
        return (8 - rank) * 8 + file
    }

    private fun getMapFromBoard(board: Array<Piece?>): Map<Int, Piece?> {
        return board.mapIndexed { index, piece -> index to piece }.toMap()
    }
}
