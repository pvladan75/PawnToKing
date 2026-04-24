package com.program.pawntoking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.entities.LessonEntity
import com.program.pawntoking.data.local.entities.SubsectionEntity
import kotlinx.coroutines.flow.*

class SubsectionViewModel(private val repository: GameRepository) : ViewModel() {

    private val _subsections = MutableStateFlow<List<SubsectionEntity>>(emptyList())
    val subsections: StateFlow<List<SubsectionEntity>> = _subsections.asStateFlow()

    private val _lessonsBySubsection = MutableStateFlow<Map<String, List<LessonEntity>>>(emptyMap())
    val lessonsBySubsection: StateFlow<Map<String, List<LessonEntity>>> = _lessonsBySubsection.asStateFlow()

    fun loadModuleContent(moduleId: String) {
        repository.getSubsectionsForModule(moduleId)
            .onEach { subsections ->
                _subsections.value = subsections
                subsections.forEach { subsection ->
                    repository.getLessonsForSubsection(subsection.id)
                        .onEach { lessons ->
                            _lessonsBySubsection.update { currentMap ->
                                currentMap + (subsection.id to lessons)
                            }
                        }
                        .launchIn(viewModelScope)
                }
            }
            .launchIn(viewModelScope)
    }
}
