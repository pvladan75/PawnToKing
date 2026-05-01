package com.program.pawntoking.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vodič za korišćenje") },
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HelpSection(
                title = "Pomeranje figura",
                icon = Icons.Default.PlayArrow,
                content = "Figure možeš pomerati na dva načina, koje možeš promeniti u podešavanjima:\n\n" +
                        "1. Povuci i pusti (Drag & Drop): Uhvati figuru i odvuci je na željeno polje.\n" +
                        "2. Klikni na polja: Prvo klikni na figuru koju želiš da pomeriš, a zatim na ciljno polje."
            )

            HelpSection(
                title = "Rešavanje lekcija",
                icon = Icons.Default.CheckCircle,
                content = "U lekcijama tvoj zadatak je da pronađeš najbolji potez. " +
                        "Ako pogrešiš, aplikacija će ti dati povratnu informaciju. " +
                        "Zelene strelice se mogu pojaviti da ti pokažu bolji nastavak u određenim pozicijama."
            )

            HelpSection(
                title = "Analiza i Evaluacija",
                icon = Icons.Default.Info,
                content = "U modulu završnica možeš videti numeričku evaluaciju (npr. +2.5 ili M3). " +
                        "Pozitivan broj znači prednost za belog, a negativan za crnog. " +
                        "'M' označava neizbežan mat u tom broju poteza. " +
                        "Stockfish 17 engine u realnom vremenu analizira svaki tvoj potez."
            )

            HelpSection(
                title = "Podešavanja",
                icon = Icons.Default.Settings,
                content = "Klikom na zupčanik na glavnom ekranu možeš promeniti temu aplikacije (Svetla/Tamna) " +
                        "ili izabrati drugu boju šahovske table koja ti najviše odgovara za rad."
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Verzija 1.0.0 - PawnToKing",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun HelpSection(
    title: String,
    icon: ImageVector,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
