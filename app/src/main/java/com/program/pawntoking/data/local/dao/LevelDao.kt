package com.program.pawntoking.data.local.dao

import androidx.room.*
import com.program.pawntoking.data.local.entities.LevelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LevelDao {
    @Query("SELECT * FROM levels WHERE moduleId = :moduleId")
    fun getLevelsForModule(moduleId: String): Flow<List<LevelEntity>>

    @Query("SELECT * FROM levels WHERE moduleId = :moduleId LIMIT 1")
    suspend fun getFirstLevelForModule(moduleId: String): LevelEntity?

    @Query("SELECT * FROM levels WHERE levelId = :levelId")
    suspend fun getLevelById(levelId: String): LevelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLevels(levels: List<LevelEntity>)

    @Query("SELECT * FROM levels LIMIT 1")
    suspend fun getAnyLevel(): LevelEntity?
}
