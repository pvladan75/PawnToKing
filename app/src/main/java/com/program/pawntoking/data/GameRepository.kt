package com.program.pawntoking.data

import android.content.Context
import com.program.pawntoking.data.local.AppDatabase
import com.program.pawntoking.data.local.entities.LevelEntity
import com.program.pawntoking.data.local.entities.ModuleEntity
import com.program.pawntoking.data.remote.ChessConfigDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

class GameRepository(
    private val database: AppDatabase,
    private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getContext(): Context = context

    suspend fun syncDataIfNeeded() = withContext(Dispatchers.IO) {
        try {
            android.util.Log.e("GameRepository", "Starting data sync check")
            val inputStream = context.assets.open("chess_levels_config.json")
            val reader = InputStreamReader(inputStream)
            val configString = reader.readText()
            val config = json.decodeFromString<ChessConfigDTO>(configString)
            
            for (moduleDto in config.modules) {
                val existingModule = database.moduleDao().getModuleById(moduleDto.id)
                if (existingModule == null) {
                    android.util.Log.e("GameRepository", "Inserting missing module: ${moduleDto.id}")
                    database.moduleDao().insertModules(listOf(
                        ModuleEntity(moduleDto.id, moduleDto.title, moduleDto.isUnlocked)
                    ))
                    
                    val levels = moduleDto.levels.map { level ->
                        LevelEntity(
                            level.levelId,
                            level.moduleId,
                            level.initialFen,
                            level.targetCondition
                        )
                    }
                    database.levelDao().insertLevels(levels)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("GameRepository", "Error during sync", e)
        }
    }

    fun getAllModules() = database.moduleDao().getAllModules()

    suspend fun getLevelById(levelId: String) = database.levelDao().getLevelById(levelId)

    suspend fun getFirstLevelIdForModule(moduleId: String): String? {
        return withContext(Dispatchers.IO) {
             database.levelDao().getFirstLevelForModule(moduleId)?.levelId
        }
    }
}
