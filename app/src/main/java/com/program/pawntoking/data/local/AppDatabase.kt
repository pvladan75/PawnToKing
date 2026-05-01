package com.program.pawntoking.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.program.pawntoking.data.local.dao.*
import com.program.pawntoking.data.local.entities.*

@Database(
    entities = [
        ModuleEntity::class,
        SubsectionEntity::class,
        LessonEntity::class,
        ProgressEntity::class,
        UserEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moduleDao(): ModuleDao
    abstract fun subsectionDao(): SubsectionDao
    abstract fun lessonDao(): LessonDao
    abstract fun progressDao(): ProgressDao
    abstract fun userDao(): UserDao
}
