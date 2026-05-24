package com.goalgetter.app.data.repository

import com.goalgetter.app.data.dao.UserDao
import com.goalgetter.app.data.model.User
import com.goalgetter.app.data.remote.SupabaseClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AuthUser(
    val id: String,
    val email: String,
    val displayName: String? = null,
    val avatarUrl: String? = null
)

class AuthRepository(
    private val userDao: UserDao,
    private val supabaseClient: SupabaseClient
) {
    suspend fun signUp(
        email: String,
        password: String,
        displayName: String? = null
    ): Result<AuthUser> = runCatching {
        val authUser = supabaseClient.signUp(email, password)
        val user = User(
            id = authUser.id,
            email = authUser.email,
            displayName = displayName,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        userDao.insert(user)
        authUser
    }

    suspend fun signIn(email: String, password: String): Result<AuthUser> = runCatching {
        val authUser = supabaseClient.signIn(email, password)
        val user = User(
            id = authUser.id,
            email = authUser.email,
            displayName = authUser.displayName,
            avatarUrl = authUser.avatarUrl,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        userDao.insert(user)
        authUser
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        supabaseClient.signOut()
    }

    suspend fun getCurrentUser(): AuthUser? {
        return supabaseClient.getCurrentUser()
    }

    fun observeCurrentUser(userId: String): Flow<User?> {
        return userDao.observeUser(userId)
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String?,
        avatarUrl: String?,
        bio: String?
    ): Result<User> = runCatching {
        val user = userDao.getUserById(userId) ?: throw Exception("User not found")
        val updatedUser = user.copy(
            displayName = displayName ?: user.displayName,
            avatarUrl = avatarUrl ?: user.avatarUrl,
            bio = bio ?: user.bio,
            updatedAt = System.currentTimeMillis()
        )
        userDao.update(updatedUser)
        supabaseClient.updateUserProfile(userId, updatedUser)
        updatedUser
    }

    suspend fun getUser(userId: String): User? {
        return userDao.getUserById(userId)
    }
}
