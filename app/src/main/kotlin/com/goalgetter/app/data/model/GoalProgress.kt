package com.goalgetter.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "goal_progress",
    foreignKeys = [
        ForeignKey(
            entity = Goal::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class GoalProgress(
    @PrimaryKey
    val id: String,
    val goalId: String,
    val date: Long, // Unix timestamp (date only)
    val value: Double? = null,
    val notes: String? = null,
    val completed: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = true
)

@Serializable
data class GoalProgressResponse(
    val id: String,
    val goal_id: String,
    val date: String,
    val value: Double? = null,
    val notes: String? = null,
    val completed: Boolean,
    val created_at: String,
    val updated_at: String
)
