package com.program.pawntoking.domain.engine

import com.program.pawntoking.domain.model.*
import kotlin.math.abs

class ChessGameEngine(initialFen: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1") {
    var board: Array<Piece?> = Array(64) { null }
        private set

    var currentTurn: PieceColor = PieceColor.WHITE
        private set

    var enPassantSquare: Int? = null
        private set
    var canWhiteCastleKingside: Boolean = true
        private set
    var canWhiteCastleQueenside: Boolean = true
        private set
    var canBlackCastleKingside: Boolean = true
        private set
    var canBlackCastleQueenside: Boolean = true
        private set
    var halfMoveClock: Int = 0
        private set

    init {
        resetGame(initialFen)
    }

    fun resetGame(fen: String) {
        board = Array(64) { null }
        loadFen(fen)
    }

    private fun loadFen(fen: String) {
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
                    }
                    col++
                }
            }
        }
        currentTurn = if (parts.size > 1 && parts[1] == "b") PieceColor.BLACK else PieceColor.WHITE
        
        val castling = if (parts.size > 2) parts[2] else "-"
        canWhiteCastleKingside = castling.contains('K')
        canWhiteCastleQueenside = castling.contains('Q')
        canBlackCastleKingside = castling.contains('k')
        canBlackCastleQueenside = castling.contains('q')

        val ep = if (parts.size > 3) parts[3] else "-"
        enPassantSquare = if (ep == "-") null else chessCoordsToIndex(ep)
    }

    private fun chessCoordsToIndex(coords: String): Int? {
        if (coords.length != 2) return null
        val file = coords[0] - 'a'
        val rank = coords[1].digitToIntOrNull() ?: return null
        if (file !in 0..7 || rank !in 1..8) return null
        return (8 - rank) * 8 + file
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
        
        val castling = StringBuilder()
        if (canWhiteCastleKingside) castling.append('K')
        if (canWhiteCastleQueenside) castling.append('Q')
        if (canBlackCastleKingside) castling.append('k')
        if (canBlackCastleQueenside) castling.append('q')
        if (castling.isEmpty()) castling.append('-')
        sb.append(" $castling")

        sb.append(" ${enPassantSquare?.toChessCoords() ?: "-"}")
        sb.append(" 0 1") 
        return sb.toString()
    }

    fun getLegalMoves(square: Int): List<Move> {
        val piece = board[square] ?: return emptyList()
        if (piece.color != currentTurn) return emptyList()

        val moves = mutableListOf<Move>()
        when (piece.type) {
            PieceType.PAWN -> getPawnMoves(square, piece, moves)
            PieceType.KNIGHT -> getKnightMoves(square, piece, moves)
            PieceType.BISHOP -> getSlidingMoves(square, piece, moves, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
            PieceType.ROOK -> getSlidingMoves(square, piece, moves, listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
            PieceType.QUEEN -> getSlidingMoves(square, piece, moves, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1))
            PieceType.KING -> getKingMoves(square, piece, moves)
        }

        return moves.filter { !leavesKingInCheck(it, piece.color) }
    }

    private fun getPawnMoves(square: Int, piece: Piece, moves: MutableList<Move>) {
        val direction = if (piece.color == PieceColor.WHITE) -1 else 1
        val row = square / 8
        val col = square % 8
        val promoRow = if (piece.color == PieceColor.WHITE) 0 else 7

        // Forward 1
        val nextRow = row + direction
        if (isValid(nextRow, col) && board[nextRow * 8 + col] == null) {
            if (nextRow == promoRow) {
                listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).forEach {
                    moves.add(Move(square, nextRow * 8 + col, it))
                }
            } else {
                moves.add(Move(square, nextRow * 8 + col))
                // Forward 2
                val startRow = if (piece.color == PieceColor.WHITE) 6 else 1
                val forward2Row = row + 2 * direction
                if (row == startRow && board[forward2Row * 8 + col] == null) {
                    moves.add(Move(square, forward2Row * 8 + col))
                }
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
                    if (targetRow == promoRow) {
                        listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).forEach {
                            moves.add(Move(square, targetSquare, it))
                        }
                    } else {
                        moves.add(Move(square, targetSquare))
                    }
                } else if (targetSquare == enPassantSquare) {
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
            val nr = row + dr; val nc = col + dc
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
            var nr = row + dr; var nc = col + dc
            while (isValid(nr, nc)) {
                val targetSquare = nr * 8 + nc
                val targetPiece = board[targetSquare]
                if (targetPiece == null) {
                    moves.add(Move(square, targetSquare))
                } else {
                    if (targetPiece.color != piece.color) moves.add(Move(square, targetSquare))
                    break
                }
                nr += dr; nc += dc
            }
        }
    }

    private fun getKingMoves(square: Int, piece: Piece, moves: MutableList<Move>) {
        val row = square / 8
        val col = square % 8
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = row + dr; val nc = col + dc
                if (isValid(nr, nc)) {
                    val targetSquare = nr * 8 + nc
                    if (board[targetSquare] == null || board[targetSquare]?.color != piece.color) {
                        moves.add(Move(square, targetSquare))
                    }
                }
            }
        }

        // Castling
        if (piece.color == PieceColor.WHITE) {
            if (canWhiteCastleKingside && square == 60 && board[61] == null && board[62] == null) {
                if (!isSquareAttacked(60, PieceColor.BLACK) && !isSquareAttacked(61, PieceColor.BLACK) && !isSquareAttacked(62, PieceColor.BLACK)) {
                    moves.add(Move(60, 62))
                }
            }
            if (canWhiteCastleQueenside && square == 60 && board[59] == null && board[58] == null && board[57] == null) {
                if (!isSquareAttacked(60, PieceColor.BLACK) && !isSquareAttacked(59, PieceColor.BLACK) && !isSquareAttacked(58, PieceColor.BLACK)) {
                    moves.add(Move(60, 58))
                }
            }
        } else {
            if (canBlackCastleKingside && square == 4 && board[5] == null && board[6] == null) {
                if (!isSquareAttacked(4, PieceColor.WHITE) && !isSquareAttacked(5, PieceColor.WHITE) && !isSquareAttacked(6, PieceColor.WHITE)) {
                    moves.add(Move(4, 6))
                }
            }
            if (canBlackCastleQueenside && square == 4 && board[3] == null && board[2] == null && board[1] == null) {
                if (!isSquareAttacked(4, PieceColor.WHITE) && !isSquareAttacked(3, PieceColor.WHITE) && !isSquareAttacked(2, PieceColor.WHITE)) {
                    moves.add(Move(4, 2))
                }
            }
        }
    }

    fun makeMove(move: Move) {
        val piece = board[move.fromSquare] ?: return

        // 1. En Passant Capture
        if (piece.type == PieceType.PAWN && move.toSquare == enPassantSquare) {
            val direction = if (piece.color == PieceColor.WHITE) 1 else -1
            board[move.toSquare + 8 * direction] = null
        }

        // 2. Castling Move
        if (piece.type == PieceType.KING && abs(move.fromSquare % 8 - move.toSquare % 8) == 2) {
            when (move.toSquare) {
                62 -> { board[61] = board[63]; board[63] = null }
                58 -> { board[59] = board[56]; board[56] = null }
                6 -> { board[5] = board[7]; board[7] = null }
                2 -> { board[3] = board[0]; board[0] = null }
            }
        }

        // 3. Update Castling Rights
        if (piece.type == PieceType.KING) {
            if (piece.color == PieceColor.WHITE) {
                canWhiteCastleKingside = false; canWhiteCastleQueenside = false
            } else {
                canBlackCastleKingside = false; canBlackCastleQueenside = false
            }
        } else if (piece.type == PieceType.ROOK) {
            when (move.fromSquare) {
                63 -> canWhiteCastleKingside = false
                56 -> canWhiteCastleQueenside = false
                7 -> canBlackCastleKingside = false
                0 -> canBlackCastleQueenside = false
            }
        }
        if (move.toSquare == 63) canWhiteCastleKingside = false
        if (move.toSquare == 56) canWhiteCastleQueenside = false
        if (move.toSquare == 7) canBlackCastleKingside = false
        if (move.toSquare == 0) canBlackCastleQueenside = false

        // 4. Next En Passant Square
        val nextEP = if (piece.type == PieceType.PAWN && abs(move.fromSquare / 8 - move.toSquare / 8) == 2) {
            (move.fromSquare + move.toSquare) / 2
        } else null

        // 5. Execute
        board[move.toSquare] = move.promotionPiece?.let { Piece(it, piece.color) } ?: piece
        board[move.fromSquare] = null
        enPassantSquare = nextEP
        currentTurn = currentTurn.opposite()
    }

    fun getAllLegalMoves(color: PieceColor): List<Move> {
        val allMoves = mutableListOf<Move>()
        for (i in 0..63) {
            val piece = board[i]
            if (piece != null && piece.color == color) allMoves.addAll(getLegalMoves(i))
        }
        return allMoves
    }

    private fun leavesKingInCheck(move: Move, color: PieceColor): Boolean {
        val originalFrom = board[move.fromSquare]
        val originalTo = board[move.toSquare]
        
        var epCapturedPiece: Piece? = null
        var epCapturedSquare: Int? = null
        if (originalFrom?.type == PieceType.PAWN && move.toSquare == enPassantSquare && (move.fromSquare % 8 != move.toSquare % 8)) {
            val direction = if (color == PieceColor.WHITE) 1 else -1
            epCapturedSquare = move.toSquare + 8 * direction
            epCapturedPiece = board[epCapturedSquare]
            board[epCapturedSquare] = null
        }

        board[move.toSquare] = originalFrom
        board[move.fromSquare] = null
        val kingSquare = board.indexOfFirst { it?.type == PieceType.KING && it.color == color }
        val inCheck = if (kingSquare != -1) isSquareAttacked(kingSquare, color.opposite()) else false
        
        board[move.fromSquare] = originalFrom
        board[move.toSquare] = originalTo
        if (epCapturedSquare != null) board[epCapturedSquare] = epCapturedPiece
        
        return inCheck
    }

    private fun isSquareAttacked(square: Int, attackerColor: PieceColor): Boolean {
        val r = square / 8; val c = square % 8
        
        val knightOffsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
        for ((dr, dc) in knightOffsets) {
            val nr = r + dr; val nc = c + dc
            if (isValid(nr, nc)) {
                val p = board[nr * 8 + nc]
                if (p?.type == PieceType.KNIGHT && p.color == attackerColor) return true
            }
        }

        val slidingDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in slidingDirs) {
            var nr = r + dr; var nc = c + dc
            while (isValid(nr, nc)) {
                val p = board[nr * 8 + nc]
                if (p != null) {
                    if (p.color == attackerColor) {
                        val isDiag = abs(dr) == 1 && abs(dc) == 1
                        if (isDiag && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                        if (!isDiag && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    }
                    break
                }
                nr += dr; nc += dc
            }
        }

        val pawnDir = if (attackerColor == PieceColor.WHITE) 1 else -1
        for (dc in listOf(-1, 1)) {
            val nr = r + pawnDir; val nc = c + dc
            if (isValid(nr, nc)) {
                val p = board[nr * 8 + nc]
                if (p?.type == PieceType.PAWN && p.color == attackerColor) return true
            }
        }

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

    fun isInCheck(color: PieceColor): Boolean {
        val kingSquare = board.indexOfFirst { it?.type == PieceType.KING && it.color == color }
        return if (kingSquare != -1) isSquareAttacked(kingSquare, color.opposite()) else false
    }

    fun isCheckmate(): Boolean {
        if (!isInCheck(currentTurn)) return false
        return getAllLegalMoves(currentTurn).isEmpty()
    }

    fun isStalemate(): Boolean {
        if (isInCheck(currentTurn)) return false
        return getAllLegalMoves(currentTurn).isEmpty()
    }

    fun copy(): ChessGameEngine {
        val newEngine = ChessGameEngine()
        newEngine.board = this.board.copyOf()
        newEngine.currentTurn = this.currentTurn
        newEngine.enPassantSquare = this.enPassantSquare
        newEngine.canWhiteCastleKingside = this.canWhiteCastleKingside
        newEngine.canWhiteCastleQueenside = this.canWhiteCastleQueenside
        newEngine.canBlackCastleKingside = this.canBlackCastleKingside
        newEngine.canBlackCastleQueenside = this.canBlackCastleQueenside
        return newEngine
    }
}

fun Int.toChessCoords(): String {
    val col = 'a' + (this % 8)
    val row = 8 - (this / 8)
    return "$col$row"
}
