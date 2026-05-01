package com.program.pawntoking.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.times
import androidx.compose.ui.zIndex
import com.program.pawntoking.R
import com.program.pawntoking.data.local.datastore.BoardTheme
import com.program.pawntoking.data.local.datastore.MoveMethod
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
    isFlipped: Boolean = false,
    arrows: List<ChessArrow> = emptyList(),
    moveMethod: MoveMethod = MoveMethod.DRAG,
    boardTheme: BoardTheme = BoardTheme.GREEN
) {
    val labelsColor = Color.Gray
    val labelWidth = 24.dp
    
    // State za selektovanu figuru (koristi se za CLICK metod)
    var selectedSquare by remember { mutableStateOf<Int?>(null) }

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
                // Vertikalne oznake redova (8-1 ili 1-8)
                Column(
                    modifier = Modifier
                        .width(labelWidth)
                        .height(boardSize),
                    verticalArrangement = Arrangement.Top
                ) {
                    val ranks = if (isFlipped) 1..8 else 8 downTo 1
                    for (rank in ranks) {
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
                                    val displayIndex = row * 8 + col
                                    val realIndex = if (isFlipped) 63 - displayIndex else displayIndex
                                    
                                    val isDark = (row + col) % 2 != 0
                                    val isSelected = selectedSquare == realIndex
                                    
                                    val baseColor = if (isDark) boardTheme.darkColor else boardTheme.lightColor
                                    val backgroundColor = if (isSelected) Color(0xFFF6F669) else baseColor
                                    
                                    Box(
                                        modifier = Modifier
                                            .size(squareSize)
                                            .background(backgroundColor)
                                            .then(
                                                if (moveMethod == MoveMethod.CLICK) {
                                                    Modifier.clickable {
                                                        val currentPiece = boardState[realIndex]
                                                        val prevSelected = selectedSquare
                                                        
                                                        if (prevSelected == null) {
                                                            if (currentPiece != null) {
                                                                selectedSquare = realIndex
                                                            }
                                                        } else {
                                                            if (prevSelected == realIndex) {
                                                                selectedSquare = null
                                                            } else if (currentPiece?.color == boardState[prevSelected]?.color) {
                                                                selectedSquare = realIndex
                                                            } else {
                                                                onMoveMade(Move(fromSquare = prevSelected, toSquare = realIndex))
                                                                selectedSquare = null
                                                            }
                                                        }
                                                    }
                                                } else Modifier
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // Iscrtavanje figura
                    boardState.forEach { (index, piece) ->
                        if (piece != null) {
                            val displayIndex = if (isFlipped) 63 - index else index
                            key(index) {
                                if (moveMethod == MoveMethod.DRAG) {
                                    DraggablePiece(
                                        piece = piece,
                                        index = index,
                                        displayIndex = displayIndex,
                                        squareSizePx = squareSizePx,
                                        isFlipped = isFlipped,
                                        onMoveMade = onMoveMade
                                    )
                                } else {
                                    val row = displayIndex / 8
                                    val col = displayIndex % 8
                                    val x = col * squareSize
                                    val y = row * squareSize
                                    
                                    Box(
                                        modifier = Modifier
                                            .size(squareSize)
                                            .offset(x, y),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = piece.getDrawableRes()),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Iscrtavanje strelica
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        arrows.forEach { arrow ->
                            val fromIndex = if (isFlipped) 63 - arrow.from else arrow.from
                            val toIndex = if (isFlipped) 63 - arrow.to else arrow.to
                            
                            val fromRow = fromIndex / 8
                            val fromCol = fromIndex % 8
                            val toRow = toIndex / 8
                            val toCol = toIndex % 8

                            val startX = (fromCol + 0.5f) * squareSizePx
                            val startY = (fromRow + 0.5f) * squareSizePx
                            val endX = (toCol + 0.5f) * squareSizePx
                            val endY = (toRow + 0.5f) * squareSizePx

                            val start = Offset(startX, startY)
                            val end = Offset(endX, endY)

                            val arrowColor = arrow.color.copy(alpha = 0.5f)
                            val strokeWidth = 8.dp.toPx()
                            
                            drawLine(
                                color = arrowColor,
                                start = start,
                                end = end,
                                strokeWidth = strokeWidth,
                                cap = StrokeCap.Round
                            )

                            val angle = atan2(end.y - start.y, end.x - start.x)
                            val arrowHeadLength = 24.dp.toPx()
                            val arrowHeadAngle = Math.PI / 6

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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = labelWidth)
            ) {
                val files = if (isFlipped) 7 downTo 0 else 0 until 8
                for (file in files) {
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
    displayIndex: Int,
    squareSizePx: Float,
    isFlipped: Boolean,
    onMoveMade: (Move) -> Unit
) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    val row = displayIndex / 8
    val col = displayIndex % 8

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
                            val targetDisplayIndex = targetRow * 8 + targetCol
                            val targetIndex = if (isFlipped) 63 - targetDisplayIndex else targetDisplayIndex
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
            modifier = Modifier.fillMaxSize(0.9f)
        )
    }
}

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
