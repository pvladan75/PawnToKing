package com.program.pawntoking.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class EndgameConfigDTO(
    val id: String,
    val title: String,
    val isUnlocked: Boolean = true,
    val subsections: List<EndgameSubsectionDTO>
)

@Serializable
data class EndgameSubsectionDTO(
    val id: String,
    val title: String,
    val file: String
)

@Serializable
data class EndgamePositionDTO(
    val fen: String,
    val eval: Int? = null,
    val difficulty: Int? = null,
    val solution: List<String>? = null,
    val white: String? = null,
    val black: String? = null,
    val date: String? = null,
    val result: String? = null,
    val database: String? = null,
    val type: String? = null
)
