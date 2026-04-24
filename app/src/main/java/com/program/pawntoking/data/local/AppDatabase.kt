package com.program.pawntoking.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.program.pawntoking.data.local.dao.ModuleDao
import com.program.pawntoking.data.local.dao.ProgressDao
import com.program.pawntoking.data.local.dao.SubsectionDao
import com.program.pawntoking.data.local.dao.LessonDao
import com.program.pawntoking.data.local.entities.ModuleEntity
import com.program.pawntoking.data.local.entities.ProgressEntity
import com.program.pawntoking.data.local.entities.SubsectionEntity
import com.program.pawntoking.data.local.entities.LessonEntity

@Database(
    entities = [
        ModuleEntity::class,
        SubsectionEntity::class,
        LessonEntity::class,
        ProgressEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moduleDao(): ModuleDao
    abstract fun subsectionDao(): SubsectionDao
    abstract fun lessonDao(): LessonDao
    abstract fun progressDao(): ProgressDao
}
