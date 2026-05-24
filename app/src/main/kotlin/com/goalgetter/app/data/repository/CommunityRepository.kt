package com.goalgetter.app.data.repository

import com.goalgetter.app.data.dao.CommunityPostDao
import com.goalgetter.app.data.model.CommunityPost
import com.goalgetter.app.data.remote.SupabaseClient
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CommunityRepository(
    private val communityPostDao: CommunityPostDao,
    private val supabaseClient: SupabaseClient
) {
    fun getCommunityFeed(): Flow<List<CommunityPost>> {
        return communityPostDao.getCommunityFeed()
    }

    fun getUserPosts(userId: String): Flow<List<CommunityPost>> {
        return communityPostDao.getUserPosts(userId)
    }

    suspend fun createPost(
        userId: String,
        content: String,
        goalId: String? = null,
        imageUrl: String? = null
    ): Result<CommunityPost> = runCatching {
        val postId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val post = CommunityPost(
            id = postId,
            userId = userId,
            goalId = goalId,
            content = content,
            imageUrl = imageUrl,
            createdAt = now,
            updatedAt = now,
            isSynced = false
        )

        communityPostDao.insert(post)
        syncPostToSupabase(post)
        post
    }

    suspend fun deletePost(postId: String): Result<Unit> = runCatching {
        val post = communityPostDao.getPostById(postId) ?: return@runCatching
        communityPostDao.delete(post)
        supabaseClient.deletePost(postId)
    }

    suspend fun likePost(postId: String): Result<Unit> = runCatching {
        supabaseClient.likePost(postId)
    }

    suspend fun unlikePost(postId: String): Result<Unit> = runCatching {
        supabaseClient.unlikePost(postId)
    }

    private suspend fun syncPostToSupabase(post: CommunityPost) {
        runCatching {
            supabaseClient.upsertPost(post)
            communityPostDao.markAsSynced(post.id)
        }
    }

    suspend fun syncUnsyncedPosts() {
        val unsyncedPosts = communityPostDao.getUnsyncedPosts()
        unsyncedPosts.forEach { post ->
            runCatching {
                supabaseClient.upsertPost(post)
                communityPostDao.markAsSynced(post.id)
            }
        }
    }

    suspend fun syncFeedFromSupabase() {
        runCatching {
            val remotePosts = supabaseClient.getCommunityFeed()
            communityPostDao.insertAll(remotePosts)
        }
    }
}
