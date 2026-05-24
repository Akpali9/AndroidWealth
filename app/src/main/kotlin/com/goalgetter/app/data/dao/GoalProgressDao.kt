package com.goalgetter.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.goalgetter.app.data.model.GoalProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: GoalProgress)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(progressList: List<GoalProgress>)

    @Update
    suspend fun update(progress: GoalProgress)

    @Delete
    suspend fun delete(progress: GoalProgress)

    @Query("SELECT * FROM goal_progress WHERE id = :id")
    suspend fun getProgressById(id: String): GoalProgress?

    @Query("SELECT * FROM goal_progress WHERE goalId = :goalId ORDER BY date DESC")
    fun getGoalProgress(goalId: String): Flow<List<GoalProgress>>

    @Query("SELECT * FROM goal_progress WHERE goalId = :goalId AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getGoalProgressInRange(goalId: String, startDate: Long, endDate: Long): Flow<List<GoalProgress>>

    @Query("SELECT * FROM goal_progress WHERE goalId = :goalId AND date = :date")
    suspend fun getProgressForDate(goalId: String, date: Long): GoalProgress?

    @Query("SELECT * FROM goal_progress WHERE goalId IN (SELECT id FROM goals WHERE userId = :userId) AND isSynced = 0")
    suspend fun getUnsyncedProgress(userId: String): List<GoalProgress>

    @Query("DELETE FROM goal_progress WHERE goalId = :goalId")
    suspend fun deleteGoalProgress(goalId: String)

    @Query("UPDATE goal_progress SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
