package com.program.pawntoking.domain

import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.PieceType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Result of processing a user move in a lesson.
 */
sealed class MoveResult {
    /**
     * Move was correct and leads to a new state.
     * @param engineResponse Optional move played by the engine in response (in LAN format).
     * @param nextNode The next node in the decision tree.
     */
    data class Success(val engineResponse: String?, val nextNode: LessonNodeDTO) : MoveResult()

    /**
     * Move was a known mistake with a specific feedback message.
     */
    data class Mistake(val message: String) : MoveResult()

    /**
     * Move was neither correct nor a known mistake.
     */
    object Invalid : MoveResult()
}

/**
 * DTO representing the entire decision tree for a lesson.
 */
@Serializable
data class LessonTreeDTO(
    val nodes: Map<String, LessonNodeDTO>,
    val startNodeId: String = "start"
)

/**
 * DTO representing a single state (node) in the lesson.
 */
@Serializable
data class LessonNodeDTO(
    val fen: String,
    val validMoves: Map<String, MoveEdgeDTO>,
    val expectedMistakes: Map<String, String> = emptyMap(),
    val isEndpoint: Boolean = false
)

/**
 * DTO representing a transition between states.
 */
@Serializable
data class MoveEdgeDTO(
    @SerialName("nextStateId") val nextNodeId: String,
    val engineResponse: String? = null
)

/**
 * Manages the state machine for chess lessons based on pre-computed decision trees.
 */
class LessonStateManager {
    private var currentTree: LessonTreeDTO? = null
    private var currentNode: LessonNodeDTO? = null

    /**
     * Loads a lesson tree and sets the current state to the start node.
     */
    fun loadLesson(tree: LessonTreeDTO) {
        currentTree = tree
        currentNode = tree.nodes[tree.startNodeId]
    }

    /**
     * Resets the current lesson to the start node.
     */
    fun resetLesson() {
        currentTree?.let {
            currentNode = it.nodes[it.startNodeId]
        }
    }

    /**
     * Processes a move made by the user.
     * @param move LAN format string (e.g., "e2e4").
     * @return MoveResult indicating success, mistake, or invalid move.
     */
    fun processUserMove(move: String): MoveResult {
        val tree = currentTree ?: return MoveResult.Invalid
        val node = currentNode ?: return MoveResult.Invalid

        // 1. Check if it's a valid move leading to the next state
        val moveEdge = node.validMoves[move]
        if (moveEdge != null) {
            val nextNode = tree.nodes[moveEdge.nextNodeId]
            if (nextNode != null) {
                currentNode = nextNode
                return MoveResult.Success(moveEdge.engineResponse, nextNode)
            }
        }

        // 2. Check if it's an expected mistake
        val mistakeMessage = node.expectedMistakes[move]
        if (mistakeMessage != null) {
            return MoveResult.Mistake(mistakeMessage)
        }

        // 3. Otherwise, it's an invalid move for this lesson state
        return MoveResult.Invalid
    }

    /**
     * Converts a LAN format string to a domain Move object.
     */
    fun lanToMove(lan: String): Move? {
        if (lan.length < 4) return null

        return try {
            val fromFile = lan[0].lowercaseChar() - 'a'
            val fromRank = 8 - (lan[1].digitToInt())
            val toFile = lan[2].lowercaseChar() - 'a'
            val toRank = 8 - (lan[3].digitToInt())

            if (fromFile !in 0..7 || fromRank !in 0..7 || toFile !in 0..7 || toRank !in 0..7) {
                return null
            }

            val promotion = if (lan.length == 5) {
                when (lan[4].lowercaseChar()) {
                    'q' -> PieceType.QUEEN
                    'r' -> PieceType.ROOK
                    'b' -> PieceType.BISHOP
                    'n' -> PieceType.KNIGHT
                    else -> null
                }
            } else null

            Move(
                fromSquare = fromRank * 8 + fromFile,
                toSquare = toRank * 8 + toFile,
                promotionPiece = promotion
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Converts a domain Move object to a LAN format string.
     */
    fun moveToLan(move: Move): String {
        val fromFile = 'a' + (move.fromSquare % 8)
        val fromRank = 8 - (move.fromSquare / 8)
        val toFile = 'a' + (move.toSquare % 8)
        val toRank = 8 - (move.toSquare / 8)
        val promotion = when (move.promotionPiece) {
            PieceType.QUEEN -> "q"
            PieceType.ROOK -> "r"
            PieceType.BISHOP -> "b"
            PieceType.KNIGHT -> "n"
            else -> ""
        }
        return "$fromFile$fromRank$toFile$toRank$promotion"
    }

    /**
     * Returns the current state node.
     */
    fun getCurrentNode(): LessonNodeDTO? = currentNode
}
