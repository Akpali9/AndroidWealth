package com.goalgetter.app.data.repository

import com.goalgetter.app.data.dao.GoalProgressDao
import com.goalgetter.app.data.model.GoalProgress
import com.goalgetter.app.data.remote.SupabaseClient
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class GoalProgressRepository(
    private val goalProgressDao: GoalProgressDao,
    private val supabaseClient: SupabaseClient
) {
    fun getGoalProgress(goalId: String): Flow<List<GoalProgress>> {
        return goalProgressDao.getGoalProgress(goalId)
    }

    fun getGoalProgressInRange(goalId: String, startDate: Long, endDate: Long): Flow<List<GoalProgress>> {
        return goalProgressDao.getGoalProgressInRange(goalId, startDate, endDate)
    }

    suspend fun logProgress(
        goalId: String,
        date: Long,
        value: Double? = null,
        notes: String? = null,
        completed: Boolean = false
    ): Result<GoalProgress> = runCatching {
        val now = System.currentTimeMillis()
        val existingProgress = goalProgressDao.getProgressForDate(goalId, date)

        val progress = if (existingProgress != null) {
            existingProgress.copy(
                value = value ?: existingProgress.value,
                notes = notes ?: existingProgress.notes,
                completed = completed,
                updatedAt = now,
                isSynced = false
            )
        } else {
            GoalProgress(
                id = UUID.randomUUID().toString(),
                goalId = goalId,
                date = date,
                value = value,
                notes = notes,
                completed = completed,
                createdAt = now,
                updatedAt = now,
                isSynced = false
            )
        }

        goalProgressDao.insert(progress)
        syncProgressToSupabase(progress)
        progress
    }

    suspend fun deleteProgress(progressId: String): Result<Unit> = runCatching {
        val progress = goalProgressDao.getProgressById(progressId) ?: return@runCatching
        goalProgressDao.delete(progress)
        supabaseClient.deleteProgress(progressId)
    }

    private suspend fun syncProgressToSupabase(progress: GoalProgress) {
        runCatching {
            supabaseClient.upsertProgress(progress)
            goalProgressDao.markAsSynced(progress.id)
        }
    }

    suspend fun syncUnsyncedProgress(userId: String) {
        val unsyncedProgress = goalProgressDao.getUnsyncedProgress(userId)
        unsyncedProgress.forEach { progress ->
            runCatching {
                supabaseClient.upsertProgress(progress)
                goalProgressDao.markAsSynced(progress.id)
            }
        }
    }

    suspend fun syncProgressFromSupabase(goalId: String) {
        runCatching {
            val remoteProgress = supabaseClient.getProgress(goalId)
            goalProgressDao.insertAll(remoteProgress)
        }
    }
}
