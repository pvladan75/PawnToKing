package com.program.pawntoking.domain.ai

import com.program.pawntoking.domain.engine.ChessGameEngine
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.PieceColor
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.math.max
import kotlin.math.min

class ChessBot(private val engine: ChessGameEngine) {

    suspend fun calculateBestMove(depth: Int): Deferred<Move> = coroutineScope {
        async(Dispatchers.Default) {
            val color = engine.currentTurn
            val moves = engine.getAllLegalMoves(color)
            if (moves.isEmpty()) throw IllegalStateException("No legal moves available")

            var bestMove: Move? = null
            var bestValue = if (color == PieceColor.WHITE) Int.MIN_VALUE else Int.MAX_VALUE

            for (move in moves) {
                val tempEngine = engine.copy()
                tempEngine.makeMove(move)
                
                val boardValue = minimax(tempEngine, depth - 1, Int.MIN_VALUE, Int.MAX_VALUE, color == PieceColor.BLACK)
                
                if (color == PieceColor.WHITE) {
                    if (boardValue > bestValue || bestMove == null) {
                        bestValue = boardValue
                        bestMove = move
                    }
                } else {
                    if (boardValue < bestValue || bestMove == null) {
                        bestValue = boardValue
                        bestMove = move
                    }
                }
            }
            
            bestMove ?: moves.first()
        }
    }

    private fun minimax(tempEngine: ChessGameEngine, depth: Int, alpha: Int, beta: Int, isMaximizingPlayer: Boolean): Int {
        if (depth == 0) {
            return evaluateBoard(tempEngine)
        }

        val color = tempEngine.currentTurn
        val moves = tempEngine.getAllLegalMoves(color)
        
        if (moves.isEmpty()) {
            return evaluateBoard(tempEngine)
        }

        var currentAlpha = alpha
        var currentBeta = beta

        if (isMaximizingPlayer) {
            var bestVal = Int.MIN_VALUE
            for (move in moves) {
                val engineCopy = tempEngine.copy()
                engineCopy.makeMove(move)
                val value = minimax(engineCopy, depth - 1, currentAlpha, currentBeta, false)
                bestVal = max(bestVal, value)
                currentAlpha = max(currentAlpha, bestVal)
                if (currentBeta <= currentAlpha) break
            }
            return bestVal
        } else {
            var bestVal = Int.MAX_VALUE
            for (move in moves) {
                val engineCopy = tempEngine.copy()
                engineCopy.makeMove(move)
                val value = minimax(engineCopy, depth - 1, currentAlpha, currentBeta, true)
                bestVal = min(bestVal, value)
                currentBeta = min(currentBeta, bestVal)
                if (currentBeta <= currentAlpha) break
            }
            return bestVal
        }
    }

    private fun evaluateBoard(tempEngine: ChessGameEngine): Int {
        var score = 0
        for (piece in tempEngine.board) {
            if (piece != null) {
                val value = piece.type.value
                score += if (piece.color == PieceColor.WHITE) value else -value
            }
        }
        return score
    }
}
