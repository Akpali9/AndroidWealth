package com.goalgetter.app.data.repository

import com.goalgetter.app.data.dao.GoalDao
import com.goalgetter.app.data.model.Goal
import com.goalgetter.app.data.remote.SupabaseClient
import com.goalgetter.app.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class GoalRepository(
    private val goalDao: GoalDao,
    private val supabaseClient: SupabaseClient
) {
    fun getUserGoals(userId: String): Flow<List<Goal>> {
        return goalDao.getUserGoals(userId)
    }

    fun getUserActiveGoals(userId: String): Flow<List<Goal>> {
        return goalDao.getUserActiveGoals(userId)
    }

    fun getUserGoalsByCategory(userId: String, category: String): Flow<List<Goal>> {
        return goalDao.getUserGoalsByCategory(userId, category)
    }

    fun getPublicGoals(): Flow<List<Goal>> {
        return goalDao.getPublicGoals()
    }

    suspend fun createGoal(
        userId: String,
        title: String,
        description: String?,
        category: String,
        trackingType: String,
        targetValue: Double?,
        unit: String?,
        endDate: Long?,
        isPublic: Boolean
    ): Result<Goal> = runCatching {
        val goalId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val goal = Goal(
            id = goalId,
            userId = userId,
            title = title,
            description = description,
            category = category,
            trackingType = trackingType,
            targetValue = targetValue,
            currentValue = 0.0,
            unit = unit,
            startDate = now,
            endDate = endDate,
            status = "active",
            isPublic = isPublic,
            createdAt = now,
            updatedAt = now,
            isSynced = false
        )

        goalDao.insert(goal)
        syncGoalToSupabase(goal)
        goal
    }

    suspend fun updateGoal(goal: Goal): Result<Goal> = runCatching {
        val updatedGoal = goal.copy(
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        goalDao.update(updatedGoal)
        syncGoalToSupabase(updatedGoal)
        updatedGoal
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> = runCatching {
        val goal = goalDao.getGoalById(goalId) ?: return@runCatching
        goalDao.delete(goal)
        supabaseClient.deleteGoal(goalId)
    }

    suspend fun completeGoal(goalId: String): Result<Goal> = runCatching {
        val goal = goalDao.getGoalById(goalId) ?: throw Exception("Goal not found")
        val completedGoal = goal.copy(
            status = "completed",
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        goalDao.update(completedGoal)
        syncGoalToSupabase(completedGoal)
        completedGoal
    }

    suspend fun getGoal(goalId: String): Goal? {
        return goalDao.getGoalById(goalId)
    }

    private suspend fun syncGoalToSupabase(goal: Goal) {
        runCatching {
            supabaseClient.upsertGoal(goal)
            goalDao.markAsSynced(goal.id)
        }
    }

    suspend fun syncUnsyncedGoals(userId: String) {
        val unsyncedGoals = goalDao.getUnsyncedGoals(userId)
        unsyncedGoals.forEach { goal ->
            runCatching {
                supabaseClient.upsertGoal(goal)
                goalDao.markAsSynced(goal.id)
            }
        }
    }

    suspend fun syncGoalsFromSupabase(userId: String) {
        runCatching {
            val remoteGoals = supabaseClient.getGoals(userId)
            goalDao.insertAll(remoteGoals)
        }
    }
}
