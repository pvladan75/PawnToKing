package com.program.pawntoking.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "levels")
data class LevelEntity(
    @PrimaryKey val levelId: String,
    val moduleId: String,
    val initialFen: String,
    val targetCondition: String
)
