package com.program.pawntoking.data.local.dao

import androidx.room.*
import com.program.pawntoking.data.local.entities.ModuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ModuleDao {
    @Query("SELECT * FROM modules")
    fun getAllModules(): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM modules WHERE id = :id")
    suspend fun getModuleById(id: String): ModuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(modules: List<ModuleEntity>)

    @Update
    suspend fun updateModule(module: ModuleEntity)

    @Delete
    suspend fun deleteModule(module: ModuleEntity)
}
