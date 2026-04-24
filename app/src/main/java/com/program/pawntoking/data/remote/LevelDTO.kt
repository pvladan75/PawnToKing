package com.program.pawntoking.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChessConfigDTO(
    val modules: List<ModuleDTO>
)

@Serializable
data class ModuleDTO(
    val id: String,
    val title: String,
    val isUnlocked: Boolean = true,
    val subsections: List<SubsectionDTO>
)

@Serializable
data class SubsectionDTO(
    val id: String,
    val title: String,
    val lessons: List<LessonDTO>
)

@Serializable
data class LessonDTO(
    @SerialName("lessonId") val id: String,
    val title: String,
    val type: String, // THEORY or EXERCISE
    val content: String? = null,
    val initialFen: String? = null,
    val targetCondition: String? = null,
    val exampleMoves: List<String>? = null
)
