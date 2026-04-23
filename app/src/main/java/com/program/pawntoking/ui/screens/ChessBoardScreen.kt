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
import com.program.pawntoking.ui.components.ChessBoard
import com.program.pawntoking.ui.viewmodel.ChessViewModel

@Composable
fun ChessBoardScreen(
    viewModel: ChessViewModel,
    modifier: Modifier = Modifier
) {
    val boardState by viewModel.boardState
    val currentFen by viewModel.currentFen

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ChessBoard(
            boardState = boardState,
            onMoveMade = { viewModel.onMoveMade(it) }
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
}
