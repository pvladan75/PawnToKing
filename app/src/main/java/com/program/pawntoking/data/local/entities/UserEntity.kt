package com.program.pawntoking.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val totalPoints: Int = 0,
    val isActive: Boolean = false
) {
    fun getRank(): String {
        return when {
            totalPoints >= 5000 -> "Velemajstor"
            totalPoints >= 2500 -> "Majstor"
            totalPoints >= 1200 -> "Majstorski kandidat"
            totalPoints >= 600 -> "Klupski igrač"
            totalPoints >= 300 -> "Amater"
            totalPoints >= 100 -> "Učenik"
            else -> "Početnik"
        }
    }

    fun getNextRankPoints(): Int? {
        return when {
            totalPoints < 100 -> 100
            totalPoints < 300 -> 300
            totalPoints < 600 -> 600
            totalPoints < 1200 -> 1200
            totalPoints < 2500 -> 2500
            totalPoints < 5000 -> 5000
            else -> null
        }
    }
}
