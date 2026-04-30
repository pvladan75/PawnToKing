package com.program.pawntoking.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.program.pawntoking.data.local.entities.LessonEntity
import com.program.pawntoking.data.local.entities.SubsectionEntity
import com.program.pawntoking.ui.viewmodel.SubsectionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubsectionSelectionScreen(
    viewModel: SubsectionViewModel,
    moduleId: String,
    onBackClick: () -> Unit,
    onLessonTheoryClick: (String) -> Unit,
    onLessonExerciseClick: (String) -> Unit,
    onEndgameClick: (String) -> Unit
) {
    val subsections by viewModel.subsections.collectAsState()
    val lessonsBySubsection by viewModel.lessonsBySubsection.collectAsState()

    LaunchedEffect(moduleId) {
        viewModel.loadModuleContent(moduleId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (moduleId == "m2_endgames") "Završnice" else "Podsekcije") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(subsections) { subsection ->
                SubsectionCard(
                    subsection = subsection,
                    lessons = lessonsBySubsection[subsection.id] ?: emptyList(),
                    isEndgameModule = moduleId == "m2_endgames",
                    onLessonTheoryClick = onLessonTheoryClick,
                    onLessonExerciseClick = onLessonExerciseClick,
                    onEndgameClick = onEndgameClick
                )
            }
        }
    }
}

@Composable
fun SubsectionCard(
    subsection: SubsectionEntity,
    lessons: List<LessonEntity>,
    isEndgameModule: Boolean,
    onLessonTheoryClick: (String) -> Unit,
    onLessonExerciseClick: (String) -> Unit,
    onEndgameClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isEndgameModule) { 
                if (isEndgameModule) onEndgameClick(subsection.id) 
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = subsection.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            if (!isEndgameModule) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                lessons.forEach { lesson ->
                    LessonRow(
                        lesson = lesson,
                        onClick = {
                            if (lesson.type == "THEORY") {
                                onLessonTheoryClick(lesson.id)
                            } else {
                                onLessonExerciseClick(lesson.id)
                            }
                        }
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Klikni za vežbu protiv Stockfish-a",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LessonRow(
    lesson: LessonEntity,
    onClick: () -> Unit
) {
    val icon: ImageVector = if (lesson.type == "THEORY") {
        Icons.Default.Info
    } else {
        Icons.Default.Star
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = lesson.type,
                tint = if (lesson.type == "THEORY") 
                    MaterialTheme.colorScheme.secondary 
                else 
                    MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (lesson.type == "THEORY") "Teorija" else "Vežba",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
