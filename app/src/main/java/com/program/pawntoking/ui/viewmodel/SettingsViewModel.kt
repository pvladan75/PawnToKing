package com.program.pawntoking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.local.datastore.BoardTheme
import com.program.pawntoking.data.local.datastore.MoveMethod
import com.program.pawntoking.data.local.datastore.SettingsManager
import com.program.pawntoking.data.local.datastore.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settingsManager: SettingsManager) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settingsManager.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.AUTO)

    val moveMethod: StateFlow<MoveMethod> = settingsManager.moveMethod
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MoveMethod.DRAG)

    val boardTheme: StateFlow<BoardTheme> = settingsManager.boardTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BoardTheme.GREEN)

    val pieceStyle: StateFlow<String> = settingsManager.pieceStyle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "default")

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsManager.setThemeMode(mode)
        }
    }

    fun setMoveMethod(method: MoveMethod) {
        viewModelScope.launch {
            settingsManager.setMoveMethod(method)
        }
    }

    fun setBoardTheme(theme: BoardTheme) {
        viewModelScope.launch {
            settingsManager.setBoardTheme(theme)
        }
    }

    fun setPieceStyle(style: String) {
        viewModelScope.launch {
            settingsManager.setPieceStyle(style)
        }
    }
}
