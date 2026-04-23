package com.program.pawntoking.domain.model

data class Move(
    val fromSquare: Int,
    val toSquare: Int,
    val promotionPiece: PieceType? = null
)
