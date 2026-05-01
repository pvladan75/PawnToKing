package com.program.pawntoking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.program.pawntoking.domain.model.Move
import com.program.pawntoking.domain.model.PieceColor
import com.program.pawntoking.domain.model.PieceType
import com.program.pawntoking.ui.components.ChessBoard
import com.program.pawntoking.ui.components.PromotionDialog
import com.program.pawntoking.ui.viewmodel.LessonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonBoardScreen(
    viewModel: LessonViewModel,
    lessonId: String,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
) {
    val boardState by viewModel.boardState
    val lessonTitle by viewModel.lessonTitle
    val feedbackMessage by viewModel.feedbackMessage
    val moveMethod by viewModel.moveMethod.collectAsState()
    val boardTheme by viewModel.boardTheme.collectAsState()

    var pendingPromotionMove by remember { mutableStateOf<Move?>(null) }
    var promotionColor by remember { mutableStateOf(PieceColor.WHITE) }

    LaunchedEffect(lessonId) {
        viewModel.loadLesson(lessonId)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(lessonTitle) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.restartLesson() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart")
                    }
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
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            feedbackMessage?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            } ?: run {
                Text(
                    text = "Tvoj je potez. Pronađi najbolje rešenje!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = { viewModel.restartLesson() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Resetuj poziciju")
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
