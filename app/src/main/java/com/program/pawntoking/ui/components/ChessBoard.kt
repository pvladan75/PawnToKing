package com.program.pawntoking.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.program.pawntoking.R
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.Piece
import com.program.pawntoking.domain.model.PieceColor
import com.program.pawntoking.domain.model.PieceType
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Podaci o strelici na šahovskoj tabli.
 */
data class ChessArrow(
    val from: Int,
    val to: Int,
    val color: Color
)

/**
 * Komponenta šahovske table.
 */
@Composable
fun ChessBoard(
    boardState: Map<Int, Piece?>,
    onMoveMade: (Move) -> Unit,
    modifier: Modifier = Modifier,
    arrows: List<ChessArrow> = emptyList()
) {
    val labelsColor = Color.Gray
    val labelWidth = 24.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        val boardSize = maxWidth - labelWidth
        val squareSize = boardSize / 8
        val squareSizePx = with(LocalDensity.current) { squareSize.toPx() }

        Column {
            Row(verticalAlignment = Alignment.Top) {
                // Vertikalne oznake redova (8-1)
                Column(
                    modifier = Modifier
                        .width(labelWidth)
                        .height(boardSize),
                    verticalArrangement = Arrangement.Top
                ) {
                    for (rank in 8 downTo 1) {
                        Box(
                            modifier = Modifier
                                .height(squareSize)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rank.toString(),
                                fontSize = 12.sp,
                                color = labelsColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Tabla sa poljima i figurama
                Box(
                    modifier = Modifier.size(boardSize)
                ) {
                    // Iscrtavanje kvadrata
                    Column {
                        for (row in 0 until 8) {
                            Row {
                                for (col in 0 until 8) {
                                    val isDark = (row + col) % 2 != 0
                                    val backgroundColor = if (isDark) Color(0xFF769656) else Color(0xFFEEEED2)
                                    Box(
                                        modifier = Modifier
                                            .size(squareSize)
                                            .background(backgroundColor)
                                    )
                                }
                            }
                        }
                    }

                    // Iscrtavanje figura
                    boardState.forEach { (index, piece) ->
                        if (piece != null) {
                            key(index) {
                                DraggablePiece(
                                    piece = piece,
                                    index = index,
                                    squareSizePx = squareSizePx,
                                    onMoveMade = onMoveMade
                                )
                            }
                        }
                    }

                    // Iscrtavanje strelica (iznad figura sa alpha providnošću)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        arrows.forEach { arrow ->
                            val fromRow = arrow.from / 8
                            val fromCol = arrow.from % 8
                            val toRow = arrow.to / 8
                            val toCol = arrow.to % 8

                            val startX = (fromCol + 0.5f) * squareSizePx
                            val startY = (fromRow + 0.5f) * squareSizePx
                            val endX = (toCol + 0.5f) * squareSizePx
                            val endY = (toRow + 0.5f) * squareSizePx

                            val start = Offset(startX, startY)
                            val end = Offset(endX, endY)

                            val arrowColor = arrow.color.copy(alpha = 0.5f)
                            val strokeWidth = 8.dp.toPx()
                            
                            // Skratimo liniju malo pre kraja da se ne vidi "špic" kroz glavu strelice ako je predugačka
                            // mada je alpha 0.5f pa se vidi svakako. Ali glava strelice je lepša ako je linija do nje.
                            
                            drawLine(
                                color = arrowColor,
                                start = start,
                                end = end,
                                strokeWidth = strokeWidth,
                                cap = StrokeCap.Round
                            )

                            // Crtanje glave strelice
                            val angle = atan2(end.y - start.y, end.x - start.x)
                            val arrowHeadLength = 24.dp.toPx()
                            val arrowHeadAngle = Math.PI / 6 // 30 stepeni

                            val path = Path().apply {
                                moveTo(end.x, end.y)
                                lineTo(
                                    end.x - arrowHeadLength * cos(angle - arrowHeadAngle).toFloat(),
                                    end.y - arrowHeadLength * sin(angle - arrowHeadAngle).toFloat()
                                )
                                lineTo(
                                    end.x - arrowHeadLength * cos(angle + arrowHeadAngle).toFloat(),
                                    end.y - arrowHeadLength * sin(angle + arrowHeadAngle).toFloat()
                                )
                                close()
                            }
                            drawPath(
                                path = path,
                                color = arrowColor
                            )
                        }
                    }
                }
            }

            // Horizontalne oznake kolona (a-h)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = labelWidth)
            ) {
                for (file in 0 until 8) {
                    val letter = ('a' + file).toString()
                    Box(
                        modifier = Modifier
                            .width(squareSize)
                            .height(labelWidth),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            fontSize = 12.sp,
                            color = labelsColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DraggablePiece(
    piece: Piece,
    index: Int,
    squareSizePx: Float,
    onMoveMade: (Move) -> Unit
) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    // FEN index 0 je a8 (top-left)
    val row = index / 8
    val col = index % 8

    val initialX = col * squareSizePx
    val initialY = row * squareSizePx

    val density = LocalDensity.current
    val squareSizeDp = with(density) { squareSizePx.toDp() }

    Box(
        modifier = Modifier
            .size(squareSizeDp)
            .offset {
                IntOffset(
                    (initialX + offset.x).roundToInt(),
                    (initialY + offset.y).roundToInt()
                )
            }
            .zIndex(if (isDragging) 10f else 1f)
            .pointerInput(index) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        val finalX = initialX + offset.x + squareSizePx / 2
                        val finalY = initialY + offset.y + squareSizePx / 2
                        val targetCol = (finalX / squareSizePx).toInt()
                        val targetRow = (finalY / squareSizePx).toInt()

                        if (targetCol in 0..7 && targetRow in 0..7) {
                            val targetIndex = targetRow * 8 + targetCol
                            if (targetIndex != index) {
                                onMoveMade(Move(fromSquare = index, toSquare = targetIndex))
                            }
                        }
                        offset = Offset.Zero
                        isDragging = false
                    },
                    onDragCancel = {
                        offset = Offset.Zero
                        isDragging = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offset += dragAmount
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        val colorPrefix = if (piece.color == PieceColor.WHITE) "White" else "Black"
        val typeName = piece.type.name.lowercase().replaceFirstChar { it.uppercase() }
        
        Image(
            painter = painterResource(id = piece.getDrawableRes()),
            contentDescription = "$colorPrefix $typeName",
            modifier = Modifier.fillMaxSize(0.9f) // Blago povećano za bolju vidljivost vektora
        )
    }
}

/**
 * Mapira figuru na odgovarajući drawable resurs.
 */
fun Piece.getDrawableRes(): Int {
    return when (color) {
        PieceColor.WHITE -> when (type) {
            PieceType.PAWN -> R.drawable.w_pawn
            PieceType.ROOK -> R.drawable.w_rook
            PieceType.KNIGHT -> R.drawable.w_knight
            PieceType.BISHOP -> R.drawable.w_bishop
            PieceType.QUEEN -> R.drawable.w_queen
            PieceType.KING -> R.drawable.w_king
        }
        PieceColor.BLACK -> when (type) {
            PieceType.PAWN -> R.drawable.b_pawn
            PieceType.ROOK -> R.drawable.b_rook
            PieceType.KNIGHT -> R.drawable.b_knight
            PieceType.BISHOP -> R.drawable.b_bishop
            PieceType.QUEEN -> R.drawable.b_queen
            PieceType.KING -> R.drawable.b_king
        }
    }
}
