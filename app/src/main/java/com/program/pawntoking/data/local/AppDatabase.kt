package com.program.pawntoking.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.program.pawntoking.data.local.dao.LevelDao
import com.program.pawntoking.data.local.dao.ModuleDao
import com.program.pawntoking.data.local.dao.ProgressDao
import com.program.pawntoking.data.local.entities.LevelEntity
import com.program.pawntoking.data.local.entities.ModuleEntity
import com.program.pawntoking.data.local.entities.ProgressEntity

@Database(
    entities = [ModuleEntity::class, ProgressEntity::class, LevelEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moduleDao(): ModuleDao
    abstract fun progressDao(): ProgressDao
    abstract fun levelDao(): LevelDao
}
