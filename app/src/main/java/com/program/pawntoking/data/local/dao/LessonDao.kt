package com.program.pawntoking.data.local.dao

import androidx.room.*
import com.program.pawntoking.data.local.entities.LessonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons WHERE subsectionId = :subsectionId")
    fun getLessonsForSubsection(subsectionId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    suspend fun getLessonById(lessonId: String): LessonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Query("DELETE FROM lessons")
    suspend fun deleteAll()

    @Query("""
        SELECT lessons.* FROM lessons 
        INNER JOIN subsections ON lessons.subsectionId = subsections.id 
        WHERE subsections.moduleId = :moduleId 
        LIMIT 1
    """)
    suspend fun getFirstLessonForModule(moduleId: String): LessonEntity?
}
