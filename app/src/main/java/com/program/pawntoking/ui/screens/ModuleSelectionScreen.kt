package com.program.pawntoking.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.program.pawntoking.data.local.entities.ModuleEntity
import com.program.pawntoking.ui.viewmodel.ModuleViewModel

@Composable
fun ModuleSelectionScreen(
    viewModel: ModuleViewModel,
    onModuleClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val modules by viewModel.modules.collectAsState()

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("PawnToKing Modules") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(modules) { module ->
                ModuleItem(
                    module = module,
                    onClick = { if (module.isUnlocked) onModuleClick(module.id) }
                )
            }
        }
    }
}

@Composable
fun ModuleItem(
    module: ModuleEntity,
    onClick: () -> Unit
) {
    val opacity = if (module.isUnlocked) 1f else 0.5f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = module.isUnlocked) { onClick() }
            .alpha(opacity),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = module.title,
                style = MaterialTheme.typography.titleLarge
            )
            if (!module.isUnlocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
