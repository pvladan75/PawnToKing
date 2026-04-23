package com.program.pawntoking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.program.pawntoking.data.GameRepository

class GameViewModelFactory(private val repository: GameRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ModuleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ModuleViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(ChessViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChessViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(LessonViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // Assuming we might need context from repository if we had it exposed
            // but we can pass it via repository if we add a getter or just use application context
            // For now, let's assume repository can provide context or we pass it in constructor
            return LessonViewModel(repository.getContext()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
