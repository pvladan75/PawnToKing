package com.program.pawntoking.domain.parser

import com.program.pawntoking.domain.model.Piece
import com.program.pawntoking.domain.model.PieceColor
import com.program.pawntoking.domain.model.PieceType

object FenParser {
    fun parse(fen: String): Array<Piece?> {
        val board = arrayOfNulls<Piece>(64)
        val parts = fen.split(" ")
        val placement = parts[0]
        
        var row = 0
        var col = 0
        
        for (char in placement) {
            when {
                char == '/' -> {
                    row++
                    col = 0
                }
                char.isDigit() -> {
                    col += char.toString().toInt()
                }
                else -> {
                    val color = if (char.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                    val type = when (char.lowercaseChar()) {
                        'p' -> PieceType.PAWN
                        'r' -> PieceType.ROOK
                        'n' -> PieceType.KNIGHT
                        'b' -> PieceType.BISHOP
                        'q' -> PieceType.QUEEN
                        'k' -> PieceType.KING
                        else -> throw IllegalArgumentException("Unknown piece char: $char")
                    }
                    board[row * 8 + col] = Piece(type, color)
                    col++
                }
            }
        }
        return board
    }

    fun getTurn(fen: String): PieceColor {
        val parts = fen.split(" ")
        if (parts.size < 2) return PieceColor.WHITE
        return if (parts[1] == "w") PieceColor.WHITE else PieceColor.BLACK
    }
}
