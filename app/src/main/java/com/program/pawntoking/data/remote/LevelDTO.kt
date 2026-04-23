package com.program.pawntoking.data.remote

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
    val levels: List<LevelDTO>
)

@Serializable
data class LevelDTO(
    val levelId: String,
    val moduleId: String,
    val initialFen: String,
    val targetCondition: String
)
