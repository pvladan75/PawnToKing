package com.program.pawntoking.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.program.pawntoking.R
import com.program.pawntoking.domain.model.PieceColor
import com.program.pawntoking.domain.model.PieceType

@Composable
fun PromotionDialog(
    color: PieceColor,
    onPieceSelected: (PieceType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEEEED2) // Svetlo šahovsko polje
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Promocija pešaka",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF769656), // Tamno šahovsko polje
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PromotionItem(PieceType.QUEEN, color, onPieceSelected)
                    PromotionItem(PieceType.ROOK, color, onPieceSelected)
                    PromotionItem(PieceType.BISHOP, color, onPieceSelected)
                    PromotionItem(PieceType.KNIGHT, color, onPieceSelected)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Odaberi figuru",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun PromotionItem(
    type: PieceType,
    color: PieceColor,
    onPieceSelected: (PieceType) -> Unit
) {
    val drawableRes = when (color) {
        PieceColor.WHITE -> when (type) {
            PieceType.QUEEN -> R.drawable.w_queen
            PieceType.ROOK -> R.drawable.w_rook
            PieceType.BISHOP -> R.drawable.w_bishop
            PieceType.KNIGHT -> R.drawable.w_knight
            else -> R.drawable.w_queen
        }
        PieceColor.BLACK -> when (type) {
            PieceType.QUEEN -> R.drawable.b_queen
            PieceType.ROOK -> R.drawable.b_rook
            PieceType.BISHOP -> R.drawable.b_bishop
            PieceType.KNIGHT -> R.drawable.b_knight
            else -> R.drawable.b_queen
        }
    }

    Box(
        modifier = Modifier
            .size(64.dp)
            .background(Color(0xFF769656), RoundedCornerShape(8.dp))
            .clickable { onPieceSelected(type) }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = type.name,
            modifier = Modifier.fillMaxSize()
        )
    }
}
