package com.program.pawntoking.data.local.datastore

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode { LIGHT, DARK, AUTO }
enum class MoveMethod { DRAG, CLICK }

enum class BoardTheme(val darkColor: Color, val lightColor: Color, val label: String) {
    GREEN(Color(0xFF769656), Color(0xFFEEEED2), "Zelena"),
    BLUE(Color(0xFF86A4B1), Color(0xFFD8E2E7), "Plava"),
    BROWN(Color(0xFFB58863), Color(0xFFF0D9B5), "Drvo"),
    GRAY(Color(0xFF8A8A8A), Color(0xFFE1E1E1), "Siva");

    companion object {
        fun fromName(name: String): BoardTheme = values().find { it.name == name } ?: GREEN
    }
}

class SettingsManager(private val context: Context) {

    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val MOVE_METHOD = stringPreferencesKey("move_method")
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val PIECE_STYLE = stringPreferencesKey("piece_style")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { preferences ->
        val name = preferences[THEME_MODE] ?: ThemeMode.AUTO.name
        try { ThemeMode.valueOf(name) } catch (e: Exception) { ThemeMode.AUTO }
    }

    val moveMethod: Flow<MoveMethod> = context.dataStore.data.map { preferences ->
        val name = preferences[MOVE_METHOD] ?: MoveMethod.DRAG.name
        try { MoveMethod.valueOf(name) } catch (e: Exception) { MoveMethod.DRAG }
    }

    val boardTheme: Flow<BoardTheme> = context.dataStore.data.map { preferences ->
        val name = preferences[BOARD_THEME] ?: BoardTheme.GREEN.name
        BoardTheme.fromName(name)
    }

    val pieceStyle: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PIECE_STYLE] ?: "default"
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode.name
        }
    }

    suspend fun setMoveMethod(method: MoveMethod) {
        context.dataStore.edit { preferences ->
            preferences[MOVE_METHOD] = method.name
        }
    }

    suspend fun setBoardTheme(theme: BoardTheme) {
        context.dataStore.edit { preferences ->
            preferences[BOARD_THEME] = theme.name
        }
    }

    suspend fun setPieceStyle(style: String) {
        context.dataStore.edit { preferences ->
            preferences[PIECE_STYLE] = style
        }
    }
}
