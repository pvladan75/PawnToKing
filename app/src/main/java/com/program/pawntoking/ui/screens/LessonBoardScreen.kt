package com.program.pawntoking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.program.pawntoking.ui.components.ChessBoard
import com.program.pawntoking.ui.viewmodel.LessonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonBoardScreen(
    viewModel: LessonViewModel,
    lessonId: String,
    modifier: Modifier = Modifier
) {
    val boardState by viewModel.boardState
    val currentFen by viewModel.currentFen
    val feedbackMessage by viewModel.feedbackMessage

    // Load the lesson when the screen is first shown
    LaunchedEffect(lessonId) {
        viewModel.loadLesson("$lessonId.json")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lekcija: $lessonId") },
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
                onMoveMade = { viewModel.onMoveMade(it) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "FEN: $currentFen",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(16.dp))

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
                    text = "Napravi najbolji potez!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.restartLesson() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Resetuj lekciju")
            }
        }
    }
}
