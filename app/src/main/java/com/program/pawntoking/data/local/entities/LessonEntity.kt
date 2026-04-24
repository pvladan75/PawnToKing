package com.program.pawntoking.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lessons",
    foreignKeys = [
        ForeignKey(
            entity = SubsectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["subsectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subsectionId")]
)
data class LessonEntity(
    @PrimaryKey val id: String,
    val subsectionId: String,
    val type: String, // THEORY or EXERCISE
    val title: String,
    val content: String?,
    val initialFen: String?,
    val targetCondition: String?,
    val exampleMoves: String? // Stored as a string (e.g., JSON or comma-separated)
)
