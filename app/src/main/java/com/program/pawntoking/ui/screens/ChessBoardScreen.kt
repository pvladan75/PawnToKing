package com.program.pawntoking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.PieceColor
import com.program.pawntoking.domain.model.PieceType
import com.program.pawntoking.ui.components.ChessBoard
import com.program.pawntoking.ui.components.PromotionDialog
import com.program.pawntoking.ui.viewmodel.ChessViewModel

@Composable
fun ChessBoardScreen(
    viewModel: ChessViewModel,
    modifier: Modifier = Modifier
) {
    val boardState by viewModel.boardState
    val currentFen by viewModel.currentFen

    // State za praćenje promocije
    var pendingPromotionMove by remember { mutableStateOf<Move?>(null) }
    var promotionColor by remember { mutableStateOf(PieceColor.WHITE) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ChessBoard(
            boardState = boardState,
            onMoveMade = { move ->
                val piece = boardState[move.fromSquare]
                // Provera da li je potez promocija pešaka
                val isWhitePromotion = piece?.type == PieceType.PAWN && 
                                      piece.color == PieceColor.WHITE && 
                                      move.toSquare / 8 == 0
                val isBlackPromotion = piece?.type == PieceType.PAWN && 
                                      piece.color == PieceColor.BLACK && 
                                      move.toSquare / 8 == 7

                if (isWhitePromotion || isBlackPromotion) {
                    pendingPromotionMove = move
                    promotionColor = piece!!.color
                } else {
                    viewModel.onMoveMade(move)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Trenutna pozicija (FEN):",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = currentFen,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            lineHeight = 16.sp
        )
    }

    // Prikaz dijaloga za promociju ako je potreban
    pendingPromotionMove?.let { move ->
        PromotionDialog(
            color = promotionColor,
            onPieceSelected = { selectedType ->
                viewModel.onMoveMade(move.copy(promotionPiece = selectedType))
                pendingPromotionMove = null
            },
            onDismiss = {
                pendingPromotionMove = null
            }
        )
    }
}
