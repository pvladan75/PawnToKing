package com.program.pawntoking.ui.screens

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.program.pawntoking.R
import com.program.pawntoking.domain.parser.FenParser
import com.program.pawntoking.ui.components.ChessBoard
import com.program.pawntoking.ui.viewmodel.TheoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TheoryScreen(
    viewModel: TheoryViewModel,
    lessonId: String,
    onBackClick: () -> Unit,
    onStartExercise: (String) -> Unit
) {
    val lesson by viewModel.lesson.collectAsState()
    val scrollState = rememberScrollState()

    LaunchedEffect(lessonId) {
        viewModel.loadLesson(lessonId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(lesson?.title ?: "Teorija") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        },
        floatingActionButton = {
            if (lesson?.initialFen != null) {
                ExtendedFloatingActionButton(
                    onClick = { onStartExercise(lessonId) },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                    text = { Text("Započni vežbu") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = lesson?.title ?: "",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            val currentText by viewModel.currentText.collectAsState()

            TypewriterText(
                text = currentText,
                modifier = Modifier.fillMaxWidth()
            )

            lesson?.initialFen?.let { fen ->
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Interaktivni primer:",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                
                val boardState by viewModel.boardState.collectAsState()
                val arrows by viewModel.arrows.collectAsState()
                
                Card(
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            ChessBoard(
                                boardState = boardState,
                                arrows = arrows,
                                onMoveMade = {} // Static board for walkthrough
                            )
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            FilledTonalButton(onClick = { viewModel.previousMove() }) {
                                Text("Prethodni")
                            }
                            Button(onClick = { viewModel.nextMove() }) {
                                Text("Sledeći")
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(80.dp)) // Razmak za FAB
        }
    }
}

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    delayMillis: Long = 30L
) {
    var displayedText by remember { mutableStateOf("") }
    val context = LocalContext.current
    
    // Inicijalizacija SoundPool-a
    val soundPool = remember {
        SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .build()
            )
            .build()
    }
    
    val soundId = remember { soundPool.load(context, R.raw.typing, 1) }

    LaunchedEffect(text) {
        displayedText = ""
        text.forEach { char ->
            displayedText += char
            if (char != ' ') { // Puštamo zvuk samo za slova, ne za razmake
                soundPool.play(soundId, 0.5f, 0.5f, 1, 0, 1.0f)
            }
            kotlinx.coroutines.delay(delayMillis)
        }
    }

    // Oslobađanje resursa kada se komponenta ukloni
    DisposableEffect(Unit) {
        onDispose {
            soundPool.release()
        }
    }

    Text(
        text = displayedText,
        style = MaterialTheme.typography.bodyLarge,
        lineHeight = 24.sp,
        modifier = modifier
    )
}
