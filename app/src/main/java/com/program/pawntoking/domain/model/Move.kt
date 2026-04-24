package com.program.pawntoking.domain.model

data class Move(
    val fromSquare: Int,
    val toSquare: Int,
    val promotionPiece: PieceType? = null
) {
    companion object {
        fun fromChessCoords(coords: String): Move {
            // Primer: "e2e4"
            val fromFile = coords[0] - 'a'
            val fromRank = coords[1].digitToInt()
            val toFile = coords[2] - 'a'
            val toRank = coords[3].digitToInt()

            val fromSquare = (8 - fromRank) * 8 + fromFile
            val toSquare = (8 - toRank) * 8 + toFile

            val promotion = if (coords.length > 4) {
                when (coords[4]) {
                    'q' -> PieceType.QUEEN
                    'r' -> PieceType.ROOK
                    'b' -> PieceType.BISHOP
                    'n' -> PieceType.KNIGHT
                    else -> null
                }
            } else null

            return Move(fromSquare, toSquare, promotion)
        }
    }
}
