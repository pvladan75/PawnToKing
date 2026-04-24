package com.program.pawntoking.data.local.dao

import androidx.room.*
import com.program.pawntoking.data.local.entities.SubsectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubsectionDao {
    @Query("SELECT * FROM subsections WHERE moduleId = :moduleId")
    fun getSubsectionsForModule(moduleId: String): Flow<List<SubsectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubsections(subsections: List<SubsectionEntity>)

    @Query("DELETE FROM subsections")
    suspend fun deleteAll()
}
