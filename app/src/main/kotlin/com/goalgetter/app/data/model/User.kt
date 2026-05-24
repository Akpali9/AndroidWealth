package com.goalgetter.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String,
    val email: String,
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val theme: String = "system", // "light", "dark", "system"
    val notificationsEnabled: Boolean = true,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class UserProfile(
    val id: String,
    val email: String,
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val totalGoals: Int = 0,
    val completedGoals: Int = 0,
    val createdAt: Long
)
