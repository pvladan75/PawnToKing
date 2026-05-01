package com.program.pawntoking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.datastore.SettingsManager

class GameViewModelFactory(
    private val repository: GameRepository,
    private val settingsManager: SettingsManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ModuleViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ModuleViewModel(repository) as T
            }
            modelClass.isAssignableFrom(SubsectionViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                SubsectionViewModel(repository) as T
            }
            modelClass.isAssignableFrom(TheoryViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                TheoryViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ChessViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ChessViewModel(repository) as T
            }
            modelClass.isAssignableFrom(LessonViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                LessonViewModel(repository, settingsManager) as T
            }
            modelClass.isAssignableFrom(EndgameViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                EndgameViewModel(repository, settingsManager) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                SettingsViewModel(settingsManager) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ProfileViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
