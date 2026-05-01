package com.program.pawntoking.data

import android.content.Context
import com.program.pawntoking.data.local.AppDatabase
import com.program.pawntoking.data.local.entities.LessonEntity
import com.program.pawntoking.data.local.entities.ModuleEntity
import com.program.pawntoking.data.local.entities.SubsectionEntity
import com.program.pawntoking.data.remote.ChessConfigDTO
import com.program.pawntoking.data.remote.EndgameConfigDTO
import com.program.pawntoking.data.remote.EndgamePositionDTO
import com.program.pawntoking.domain.ai.Evaluation
import com.program.pawntoking.domain.ai.StockfishEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

class GameRepository(
    private val database: AppDatabase,
    private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val stockfishEngine = StockfishEngine(context)

    fun getContext(): Context = context

    // User Management
    fun getAllUsers() = database.userDao().getAllUsers()
    fun getActiveUser() = database.userDao().getActiveUser()

    suspend fun createUser(name: String) {
        withContext(Dispatchers.IO) {
            database.userDao().deactivateAllUsers()
            database.userDao().insertUser(com.program.pawntoking.data.local.entities.UserEntity(name = name, isActive = true))
        }
    }

    suspend fun switchUser(userId: Int) {
        withContext(Dispatchers.IO) {
            database.userDao().setActiveUser(userId)
        }
    }

    suspend fun addPoints(points: Int) {
        withContext(Dispatchers.IO) {
            database.userDao().addPointsToActiveUser(points)
        }
    }

    suspend fun prepareStockfish(): Boolean {
        return try {
            stockfishEngine.start()
            true
        } catch (e: Exception) {
            android.util.Log.e("GameRepository", "Stockfish start failed", e)
            false
        }
    }

    suspend fun getBestMove(fen: String, depth: Int = 10): String? {
        return stockfishEngine.getBestMove(fen, depth)
    }

    suspend fun getEvaluation(fen: String, depth: Int = 10): Evaluation? {
        return stockfishEngine.getEvaluation(fen, depth)
    }

    suspend fun getEndgameConfig(): EndgameConfigDTO? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.assets.open("endgames_config.json")
            val reader = InputStreamReader(inputStream)
            json.decodeFromString<EndgameConfigDTO>(reader.readText())
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getEndgamePositions(fileName: String): List<EndgamePositionDTO> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.assets.open(fileName)
            val reader = InputStreamReader(inputStream)
            json.decodeFromString<List<EndgamePositionDTO>>(reader.readText())
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun syncDataIfNeeded() = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("GameRepository", "Starting data sync check")
            
            // Sync standard modules
            val inputStream = context.assets.open("chess_levels_config.json")
            val reader = InputStreamReader(inputStream)
            val configString = reader.readText()
            val config = json.decodeFromString<ChessConfigDTO>(configString)
            
            for (moduleDto in config.modules) {
                database.moduleDao().insertModules(listOf(
                    ModuleEntity(moduleDto.id, moduleDto.title, moduleDto.isUnlocked)
                ))
                
                for (subsectionDto in moduleDto.subsections) {
                    database.subsectionDao().insertSubsections(listOf(
                        SubsectionEntity(subsectionDto.id, moduleDto.id, subsectionDto.title)
                    ))
                    
                    val lessons = subsectionDto.lessons.map { lessonDto ->
                        LessonEntity(
                            id = lessonDto.id,
                            subsectionId = subsectionDto.id,
                            type = lessonDto.type,
                            title = lessonDto.title,
                            content = lessonDto.content,
                            initialFen = lessonDto.initialFen,
                            targetCondition = lessonDto.targetCondition,
                            exampleMoves = lessonDto.exampleMoves?.joinToString(",") ?: ""
                        )
                    }
                    database.lessonDao().insertLessons(lessons)
                }
            }

            // Sync Endgames module as a virtual module (no lessons in Room for now, handled separately)
            getEndgameConfig()?.let { endgameConfig ->
                database.moduleDao().insertModules(listOf(
                    ModuleEntity(endgameConfig.id, endgameConfig.title, endgameConfig.isUnlocked)
                ))
                
                val subsections = endgameConfig.subsections.map { 
                    SubsectionEntity(it.id, endgameConfig.id, it.title)
                }
                database.subsectionDao().insertSubsections(subsections)
            }

        } catch (e: Exception) {
            android.util.Log.e("GameRepository", "Error during sync", e)
        }
    }

    fun getAllModules() = database.moduleDao().getAllModules()

    fun getSubsectionsForModule(moduleId: String) = database.subsectionDao().getSubsectionsForModule(moduleId)

    fun getLessonsForSubsection(subsectionId: String) = database.lessonDao().getLessonsForSubsection(subsectionId)

    suspend fun getLessonById(lessonId: String) = database.lessonDao().getLessonById(lessonId)

    suspend fun getFirstLessonIdForModule(moduleId: String): String? {
        return withContext(Dispatchers.IO) {
             database.lessonDao().getFirstLessonForModule(moduleId)?.id
        }
    }
}
