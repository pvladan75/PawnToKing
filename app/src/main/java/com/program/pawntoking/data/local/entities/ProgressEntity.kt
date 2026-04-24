package com.program.pawntoking.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val lessonId: String,
    val isCompleted: Boolean,
    val starsEarned: Int
)
