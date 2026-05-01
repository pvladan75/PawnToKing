package com.program.pawntoking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.PieceColor
import com.program.pawntoking.domain.model.PieceType
import com.program.pawntoking.ui.components.ChessBoard
import com.program.pawntoking.ui.components.PromotionDialog
import com.program.pawntoking.ui.viewmodel.EndgameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndgameBoardScreen(
    viewModel: EndgameViewModel,
    subsectionId: String,
    onBackClick: () -> Unit
) {
    val boardState by viewModel.boardState
    val feedbackMessage by viewModel.feedbackMessage
    val introMessage by viewModel.introMessage
    val currentEval by viewModel.currentEvaluation
    val isFlipped by viewModel.isFlipped
    val arrows by viewModel.arrows
    val moveMethod by viewModel.moveMethod.collectAsState()
    val boardTheme by viewModel.boardTheme.collectAsState()

    var pendingPromotionMove by remember { mutableStateOf<Move?>(null) }
    var promotionColor by remember { mutableStateOf(PieceColor.WHITE) }

    LaunchedEffect(subsectionId) {
        viewModel.loadEndgameSubsection(subsectionId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Završnice") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                },
                actions = {
                    Text(
                        text = "Eval: $currentEval",
                        modifier = Modifier.padding(end = 16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            introMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            ChessBoard(
                boardState = boardState,
                moveMethod = moveMethod,
                boardTheme = boardTheme,
                onMoveMade = { move ->
                    val piece = boardState[move.fromSquare]
                    val isWhitePromotion = piece?.type == PieceType.PAWN && 
                                          piece.color == PieceColor.WHITE && 
                                          move.toSquare / 8 == 0
                    val isBlackPromotion = piece?.type == PieceType.PAWN && 
                                          piece.color == PieceColor.BLACK && 
                                          move.toSquare / 8 == 7

                    if (isWhitePromotion || isBlackPromotion) {
                        pendingPromotionMove = move
                        promotionColor = piece.color
                    } else {
                        viewModel.onMoveMade(move)
                    }
                },
                isFlipped = isFlipped,
                arrows = arrows
            )

            Spacer(modifier = Modifier.height(16.dp))

            feedbackMessage?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (it.contains("Grub previd") || it.contains("izgubio prednost")) 
                            MaterialTheme.colorScheme.errorContainer 
                        else 
                            MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = it,
                        color = if (it.contains("Grub previd") || it.contains("izgubio prednost"))
                            MaterialTheme.colorScheme.onErrorContainer
                        else
                            MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.undoMove() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Restart")
                }
                
                Button(
                    onClick = { viewModel.nextPosition() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sledeća")
                }
            }
        }
    }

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
