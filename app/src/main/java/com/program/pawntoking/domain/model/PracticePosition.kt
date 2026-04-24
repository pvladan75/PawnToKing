package com.program.pawntoking.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class PracticePosition(
    val fen: String,
    val mate_in: Int
)
