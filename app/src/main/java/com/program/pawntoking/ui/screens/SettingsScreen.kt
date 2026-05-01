package com.program.pawntoking.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.program.pawntoking.data.local.datastore.BoardTheme
import com.program.pawntoking.data.local.datastore.MoveMethod
import com.program.pawntoking.data.local.datastore.ThemeMode
import com.program.pawntoking.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBackClick: () -> Unit
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val moveMethod by viewModel.moveMethod.collectAsState()
    val boardTheme by viewModel.boardTheme.collectAsState()
    val pieceStyle by viewModel.pieceStyle.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Podešavanja") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Izgled", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            SettingsOption("Tema") {
                Row {
                    ThemeRadioButton(ThemeMode.LIGHT, "Svetla", themeMode) { viewModel.setThemeMode(it) }
                    ThemeRadioButton(ThemeMode.DARK, "Tamna", themeMode) { viewModel.setThemeMode(it) }
                    ThemeRadioButton(ThemeMode.AUTO, "Auto", themeMode) { viewModel.setThemeMode(it) }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            Text("Igra", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            SettingsOption("Način pomeranja figura") {
                Column {
                    MoveMethodRadioButton(MoveMethod.DRAG, "Povuci i pusti (Drag & Drop)", moveMethod) { viewModel.setMoveMethod(it) }
                    MoveMethodRadioButton(MoveMethod.CLICK, "Klikni na polja (Click to Move)", moveMethod) { viewModel.setMoveMethod(it) }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            Text("Prilagođavanje table", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            SettingsOption("Boja polja") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BoardTheme.values().forEach { theme ->
                        BoardThemeItem(
                            theme = theme,
                            isSelected = boardTheme == theme,
                            onClick = { viewModel.setBoardTheme(theme) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Uskoro: Izbor stilova figura", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun BoardThemeItem(theme: BoardTheme, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(theme.lightColor)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = CircleShape
                )
        ) {
            // Prikazujemo mali kvadrat tamne boje unutar svetle za bolji uvid
            Box(
                modifier = Modifier
                    .size(25.dp)
                    .align(Alignment.BottomEnd)
                    .background(theme.darkColor)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(theme.label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SettingsOption(label: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
fun ThemeRadioButton(mode: ThemeMode, label: String, selectedMode: ThemeMode, onClick: (ThemeMode) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable { onClick(mode) }
            .padding(end = 16.dp)
    ) {
        RadioButton(selected = selectedMode == mode, onClick = { onClick(mode) })
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun MoveMethodRadioButton(method: MoveMethod, label: String, selectedMethod: MoveMethod, onClick: (MoveMethod) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable { onClick(method) }
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        RadioButton(selected = selectedMethod == method, onClick = { onClick(method) })
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
