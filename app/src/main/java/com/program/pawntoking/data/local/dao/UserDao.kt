package com.program.pawntoking.data.local.dao

import androidx.room.*
import com.program.pawntoking.data.local.entities.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE isActive = 1 LIMIT 1")
    fun getActiveUser(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isActive = 0")
    suspend fun deactivateAllUsers()

    @Transaction
    suspend fun setActiveUser(userId: Int) {
        deactivateAllUsers()
        val user = getUserById(userId)
        user?.let {
            updateUser(it.copy(isActive = true))
        }
    }

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): UserEntity?

    @Query("UPDATE users SET totalPoints = totalPoints + :points WHERE isActive = 1")
    suspend fun addPointsToActiveUser(points: Int)
}
