package com.goalgetter.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.goalgetter.app.data.model.CommunityPost
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityPostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: CommunityPost)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<CommunityPost>)

    @Update
    suspend fun update(post: CommunityPost)

    @Delete
    suspend fun delete(post: CommunityPost)

    @Query("SELECT * FROM community_posts WHERE id = :id")
    suspend fun getPostById(id: String): CommunityPost?

    @Query("SELECT * FROM community_posts ORDER BY createdAt DESC LIMIT :limit")
    fun getCommunityFeed(limit: Int = 50): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE userId = :userId ORDER BY createdAt DESC")
    fun getUserPosts(userId: String): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE isSynced = 0")
    suspend fun getUnsyncedPosts(): List<CommunityPost>

    @Query("DELETE FROM community_posts WHERE id = :id")
    suspend fun deletePost(id: String)

    @Query("UPDATE community_posts SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
