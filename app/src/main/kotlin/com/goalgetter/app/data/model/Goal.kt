package com.goalgetter.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val description: String? = null,
    val category: String, // "health", "career", "personal", "relationships", "finance"
    val trackingType: String, // "progress", "habit", "milestone"
    val targetValue: Double? = null,
    val currentValue: Double? = null,
    val unit: String? = null,
    val startDate: Long, // Unix timestamp
    val endDate: Long? = null,
    val status: String = "active", // "active", "completed", "abandoned"
    val isPublic: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = true // For offline-first sync
)

@Serializable
data class GoalResponse(
    val id: String,
    val user_id: String,
    val title: String,
    val description: String? = null,
    val category: String,
    val tracking_type: String,
    val target_value: Double? = null,
    val current_value: Double? = null,
    val unit: String? = null,
    val start_date: String,
    val end_date: String? = null,
    val status: String,
    val is_public: Boolean,
    val created_at: String,
    val updated_at: String
)
