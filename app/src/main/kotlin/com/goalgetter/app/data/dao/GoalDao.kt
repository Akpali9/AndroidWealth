package com.goalgetter.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.goalgetter.app.data.model.Goal
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: Goal)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<Goal>)

    @Update
    suspend fun update(goal: Goal)

    @Delete
    suspend fun delete(goal: Goal)

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun getGoalById(id: String): Goal?

    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY createdAt DESC")
    fun getUserGoals(userId: String): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND status = 'active' ORDER BY createdAt DESC")
    fun getUserActiveGoals(userId: String): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND category = :category ORDER BY createdAt DESC")
    fun getUserGoalsByCategory(userId: String, category: String): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND status = :status ORDER BY createdAt DESC")
    fun getUserGoalsByStatus(userId: String, status: String): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE isPublic = 1 ORDER BY createdAt DESC LIMIT :limit")
    fun getPublicGoals(limit: Int = 50): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedGoals(userId: String): List<Goal>

    @Query("DELETE FROM goals WHERE userId = :userId")
    suspend fun deleteAllUserGoals(userId: String)

    @Query("UPDATE goals SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
