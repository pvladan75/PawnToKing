package com.program.pawntoking.data

import android.content.Context
import com.program.pawntoking.data.local.AppDatabase
import com.program.pawntoking.data.local.entities.LessonEntity
import com.program.pawntoking.data.local.entities.ModuleEntity
import com.program.pawntoking.data.local.entities.SubsectionEntity
import com.program.pawntoking.data.remote.ChessConfigDTO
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

    suspend fun syncDataIfNeeded() = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("GameRepository", "Starting data sync check")
            val inputStream = context.assets.open("chess_levels_config.json")
            val reader = InputStreamReader(inputStream)
            val configString = reader.readText()
            val config = json.decodeFromString<ChessConfigDTO>(configString)
            
            for (moduleDto in config.modules) {
                // Insert or update Module
                database.moduleDao().insertModules(listOf(
                    ModuleEntity(moduleDto.id, moduleDto.title, moduleDto.isUnlocked)
                ))
                
                for (subsectionDto in moduleDto.subsections) {
                    // Insert or update Subsection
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
                            // U JSON-u je string, u DTO je List? Popravljamo da radi u oba slučaja
                            exampleMoves = lessonDto.exampleMoves?.joinToString(",") ?: ""
                        )
                    }
                    database.lessonDao().insertLessons(lessons)
                }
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
