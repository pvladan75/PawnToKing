package com.program.pawntoking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.entities.ModuleEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ModuleViewModel(private val repository: GameRepository) : ViewModel() {
    
    val modules: StateFlow<List<ModuleEntity>> = repository.getAllModules()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    suspend fun getFirstLevelId(moduleId: String): String? {
        return repository.getFirstLessonIdForModule(moduleId)
    }
}
