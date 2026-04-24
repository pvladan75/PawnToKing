package com.program.pawntoking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.AppDatabase
import com.program.pawntoking.ui.AppNavigation
import com.program.pawntoking.ui.theme.PawnToKingTheme
import com.program.pawntoking.ui.viewmodel.GameViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: GameRepository
    private lateinit var viewModelFactory: GameViewModelFactory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.e("MainActivity", "APP_STARTING_V2")
        android.widget.Toast.makeText(this, "Build: 22:28 - V2", android.widget.Toast.LENGTH_LONG).show()
        
        // Initialize Database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "pawn_to_king_db"
        ).fallbackToDestructiveMigration(dropAllTables = true)
         .build()

        // Initialize Repository
        repository = GameRepository(database, applicationContext)
        
        // Sync Data and Prepare Stockfish
        lifecycleScope.launch {
            repository.syncDataIfNeeded()
            // Pokušaj pripreme Stockfish engine-a (iz jniLibs foldera)
            repository.prepareStockfish()
        }

        // Initialize ViewModel Factory
        viewModelFactory = GameViewModelFactory(repository)

        enableEdgeToEdge()
        setContent {
            PawnToKingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(factory = viewModelFactory)
                }
            }
        }
    }
}
