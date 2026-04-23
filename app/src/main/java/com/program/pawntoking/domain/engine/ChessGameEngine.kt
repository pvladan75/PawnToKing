package com.program.pawntoking.domain.engine

import com.program.pawntoking.domain.model.*
import kotlin.math.abs

class ChessGameEngine(initialFen: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1") {
    var board: Array<Piece?> = Array(64) { null }
        private set

    var currentTurn: PieceColor = PieceColor.WHITE
        private set

    init {
        resetGame(initialFen)
    }

    fun resetGame(fen: String) {
        board = Array(64) { null }
        loadFen(fen)
    }

    private fun loadFen(fen: String) {
        android.util.Log.e("ChessEngine", "LOADING_FEN_START: $fen")
        val parts = fen.split(" ")
        val placement = parts[0]
        
        var row = 0
        var col = 0
        for (char in placement) {
            when {
                char == '/' -> { row++; col = 0 }
                char.isDigit() -> col += char.digitToInt()
                else -> {
                    val color = if (char.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                    val type = when (char.lowercaseChar()) {
                        'p' -> PieceType.PAWN
                        'r' -> PieceType.ROOK
                        'n' -> PieceType.KNIGHT
                        'b' -> PieceType.BISHOP
                        'q' -> PieceType.QUEEN
                        'k' -> PieceType.KING
                        else -> PieceType.PAWN
                    }
                    val index = row * 8 + col
                    if (index in 0..63) {
                        board[index] = Piece(type, color)
                        android.util.Log.e("ChessEngine", "PIECE_AT[$index] ($row,$col): $color $type")
                    }
                    col++
                }
            }
        }
        currentTurn = if (parts.size > 1 && parts[1] == "b") PieceColor.BLACK else PieceColor.WHITE
        android.util.Log.e("ChessEngine", "LOADING_FEN_DONE. Turn: $currentTurn")
    }

    fun toFen(): String {
        val sb = StringBuilder()
        for (row in 0..7) {
            var emptyCount = 0
            for (col in 0..7) {
                val piece = board[row * 8 + col]
                if (piece == null) {
                    emptyCount++
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount)
                        emptyCount = 0
                    }
                    val char = when (piece.type) {
                        PieceType.PAWN -> 'p'
                        PieceType.ROOK -> 'r'
                        PieceType.KNIGHT -> 'n'
                        PieceType.BISHOP -> 'b'
                        PieceType.QUEEN -> 'q'
                        PieceType.KING -> 'k'
                    }
                    sb.append(if (piece.color == PieceColor.WHITE) char.uppercaseChar() else char)
                }
            }
            if (emptyCount > 0) {
                sb.append(emptyCount)
            }
            if (row < 7) {
                sb.append('/')
            }
        }
        sb.append(" ${if (currentTurn == PieceColor.WHITE) 'w' else 'b'}")
        sb.append(" - - 0 1") 
        return sb.toString()
    }

    fun getLegalMoves(square: Int): List<Move> {
        val piece = board[square] ?: return emptyList()
        if (piece.color != currentTurn) return emptyList()

        val moves = mutableListOf<Move>()
        val row = square / 8
        val col = square % 8

        when (piece.type) {
            PieceType.PAWN -> getPawnMoves(square, piece, moves)
            PieceType.KNIGHT -> getKnightMoves(square, piece, moves)
            PieceType.BISHOP -> getSlidingMoves(square, piece, moves, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
            PieceType.ROOK -> getSlidingMoves(square, piece, moves, listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
            PieceType.QUEEN -> getSlidingMoves(square, piece, moves, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1))
            PieceType.KING -> getKingMoves(square, piece, moves)
        }

        // Filter moves that leave the king in check (Simplified for now)
        return moves.filter { !leavesKingInCheck(it, piece.color) }
    }

    private fun getPawnMoves(square: Int, piece: Piece, moves: MutableList<Move>) {
        val direction = if (piece.color == PieceColor.WHITE) -1 else 1
        val row = square / 8
        val col = square % 8

        // Forward 1
        val forward1 = (row + direction) * 8 + col
        if (isValid(row + direction, col) && board[forward1] == null) {
            moves.add(Move(square, forward1))
            // Forward 2
            val startRow = if (piece.color == PieceColor.WHITE) 6 else 1
            val forward2 = (row + 2 * direction) * 8 + col
            if (row == startRow && board[forward2] == null) {
                moves.add(Move(square, forward2))
            }
        }

        // Captures
        for (dc in listOf(-1, 1)) {
            val targetRow = row + direction
            val targetCol = col + dc
            if (isValid(targetRow, targetCol)) {
                val targetSquare = targetRow * 8 + targetCol
                val targetPiece = board[targetSquare]
                if (targetPiece != null && targetPiece.color != piece.color) {
                    moves.add(Move(square, targetSquare))
                }
            }
        }
    }

    private fun getKnightMoves(square: Int, piece: Piece, moves: MutableList<Move>) {
        val row = square / 8
        val col = square % 8
        val offsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
        for ((dr, dc) in offsets) {
            val nr = row + dr
            val nc = col + dc
            if (isValid(nr, nc)) {
                val targetSquare = nr * 8 + nc
                if (board[targetSquare] == null || board[targetSquare]?.color != piece.color) {
                    moves.add(Move(square, targetSquare))
                }
            }
        }
    }

    private fun getSlidingMoves(square: Int, piece: Piece, moves: MutableList<Move>, directions: List<Pair<Int, Int>>) {
        val row = square / 8
        val col = square % 8
        for ((dr, dc) in directions) {
            var nr = row + dr
            var nc = col + dc
            while (isValid(nr, nc)) {
                val targetSquare = nr * 8 + nc
                val targetPiece = board[targetSquare]
                if (targetPiece == null) {
                    moves.add(Move(square, targetSquare))
                } else {
                    if (targetPiece.color != piece.color) {
                        moves.add(Move(square, targetSquare))
                    }
                    break
                }
                nr += dr
                nc += dc
            }
        }
    }

    private fun getKingMoves(square: Int, piece: Piece, moves: MutableList<Move>) {
        val row = square / 8
        val col = square % 8
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = row + dr
                val nc = col + dc
                if (isValid(nr, nc)) {
                    val targetSquare = nr * 8 + nc
                    if (board[targetSquare] == null || board[targetSquare]?.color != piece.color) {
                        moves.add(Move(square, targetSquare))
                    }
                }
            }
        }
    }

    fun makeMove(move: Move) {
        val piece = board[move.fromSquare] ?: return
        board[move.toSquare] = move.promotionPiece?.let { Piece(it, piece.color) } ?: piece
        board[move.fromSquare] = null
        currentTurn = currentTurn.opposite()
    }

    fun getAllLegalMoves(color: PieceColor): List<Move> {
        val allMoves = mutableListOf<Move>()
        for (i in 0..63) {
            val piece = board[i]
            if (piece != null && piece.color == color) {
                allMoves.addAll(getLegalMoves(i))
            }
        }
        return allMoves
    }

    private fun leavesKingInCheck(move: Move, color: PieceColor): Boolean {
        // Temp move
        val originalFrom = board[move.fromSquare]
        val originalTo = board[move.toSquare]
        
        board[move.toSquare] = originalFrom
        board[move.fromSquare] = null
        
        val kingSquare = board.indexOfFirst { it?.type == PieceType.KING && it.color == color }
        val inCheck = if (kingSquare != -1) isSquareAttacked(kingSquare, color.opposite()) else false
        
        // Undo
        board[move.fromSquare] = originalFrom
        board[move.toSquare] = originalTo
        
        return inCheck
    }

    private fun isSquareAttacked(square: Int, attackerColor: PieceColor): Boolean {
        val r = square / 8
        val c = square % 8
        
        // Attackers: Knight
        val knightOffsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
        for ((dr, dc) in knightOffsets) {
            val nr = r + dr; val nc = c + dc
            if (isValid(nr, nc)) {
                val p = board[nr * 8 + nc]
                if (p?.type == PieceType.KNIGHT && p.color == attackerColor) return true
            }
        }

        // Attackers: Sliding (Rook, Bishop, Queen)
        val slidingDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in slidingDirs) {
            var nr = r + dr; var nc = c + dc
            while (isValid(nr, nc)) {
                val p = board[nr * 8 + nc]
                if (p != null) {
                    if (p.color == attackerColor) {
                        val isDiagonal = abs(dr) == 1 && abs(dc) == 1
                        if (isDiagonal && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                        if (!isDiagonal && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    }
                    break
                }
                nr += dr; nc += dc
            }
        }

        // Attackers: Pawn
        val pawnDir = if (attackerColor == PieceColor.WHITE) 1 else -1
        for (dc in listOf(-1, 1)) {
            val nr = r + pawnDir; val nc = c + dc
            if (isValid(nr, nc)) {
                val p = board[nr * 8 + nc]
                if (p?.type == PieceType.PAWN && p.color == attackerColor) return true
            }
        }

        // Attackers: King
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr; val nc = c + dc
                if (isValid(nr, nc)) {
                    val p = board[nr * 8 + nc]
                    if (p?.type == PieceType.KING && p.color == attackerColor) return true
                }
            }
        }

        return false
    }

    private fun isValid(r: Int, c: Int) = r in 0..7 && c in 0..7

    fun copy(): ChessGameEngine {
        val newEngine = ChessGameEngine()
        newEngine.board = this.board.copyOf()
        newEngine.currentTurn = this.currentTurn
        return newEngine
    }
}

fun Int.toChessCoords(): String {
    val col = 'a' + (this % 8)
    val row = 8 - (this / 8)
    return "$col$row"
}
