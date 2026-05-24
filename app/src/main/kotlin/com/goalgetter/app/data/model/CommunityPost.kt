package com.goalgetter.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "community_posts")
data class CommunityPost(
    @PrimaryKey
    val id: String,
    val userId: String,
    val goalId: String? = null,
    val content: String,
    val imageUrl: String? = null,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = true
)

@Serializable
data class CommunityPostResponse(
    val id: String,
    val user_id: String,
    val goal_id: String? = null,
    val content: String,
    val image_url: String? = null,
    val like_count: Int,
    val comment_count: Int,
    val created_at: String,
    val updated_at: String
)

@Serializable
data class CommunityPostWithAuthor(
    val post: CommunityPost,
    val author: UserProfile
)
