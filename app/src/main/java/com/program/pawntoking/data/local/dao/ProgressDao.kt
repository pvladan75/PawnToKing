package com.program.pawntoking.data.local.dao

import androidx.room.*
import com.program.pawntoking.data.local.entities.ProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress")
    fun getAllProgress(): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE levelId = :levelId")
    suspend fun getProgressForLevel(levelId: String): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProgress(progress: ProgressEntity)

    @Query("DELETE FROM progress")
    suspend fun clearProgress()
}
