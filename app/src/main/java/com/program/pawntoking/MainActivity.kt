package com.program.pawntoking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.AppDatabase
import com.program.pawntoking.data.local.datastore.SettingsManager
import com.program.pawntoking.data.local.datastore.ThemeMode
import com.program.pawntoking.ui.AppNavigation
import com.program.pawntoking.ui.theme.PawnToKingTheme
import com.program.pawntoking.ui.viewmodel.GameViewModelFactory
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: GameRepository
    private lateinit var settingsManager: SettingsManager
    private lateinit var viewModelFactory: GameViewModelFactory
    
    // State to keep splash screen visible
    private var isSyncing by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install Splash Screen before super.onCreate()
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        // Keep splash screen on-screen until syncing is finished
        splashScreen.setKeepOnScreenCondition { isSyncing }
        
        // Initialize SettingsManager
        settingsManager = SettingsManager(applicationContext)
        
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
            try {
                repository.syncDataIfNeeded()
                repository.prepareStockfish()
            } finally {
                // Once everything is loaded, hide the splash screen
                isSyncing = false
            }
        }

        // Initialize ViewModel Factory
        viewModelFactory = GameViewModelFactory(repository, settingsManager)

        enableEdgeToEdge()
        setContent {
            val themeMode by settingsManager.themeMode.collectAsState(initial = ThemeMode.AUTO)
            
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.AUTO -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            PawnToKingTheme(darkTheme = darkTheme) {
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
