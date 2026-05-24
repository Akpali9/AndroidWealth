package com.goalgetter.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goalgetter.app.data.model.CommunityPost
import com.goalgetter.app.data.repository.CommunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class CommunityState(
    val feed: List<CommunityPost> = emptyList(),
    val userPosts: List<CommunityPost> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class CommunityViewModel(
    private val communityRepository: CommunityRepository,
    private val userId: String
) : ViewModel() {
    private val _state = MutableStateFlow(CommunityState())
    val state: StateFlow<CommunityState> = _state.asStateFlow()

    init {
        loadCommunityFeed()
        loadUserPosts()
    }

    private fun loadCommunityFeed() {
        viewModelScope.launch {
            communityRepository.getCommunityFeed()
                .distinctUntilChanged()
                .collect { posts ->
                    _state.value = _state.value.copy(feed = posts)
                }
        }
    }

    private fun loadUserPosts() {
        viewModelScope.launch {
            communityRepository.getUserPosts(userId)
                .distinctUntilChanged()
                .collect { posts ->
                    _state.value = _state.value.copy(userPosts = posts)
                }
        }
    }

    fun createPost(
        content: String,
        goalId: String? = null,
        imageUrl: String? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            communityRepository.createPost(
                userId = userId,
                content = content,
                goalId = goalId,
                imageUrl = imageUrl
            ).onSuccess {
                _state.value = _state.value.copy(isLoading = false)
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            communityRepository.deletePost(postId).onSuccess {
                val updated = _state.value.feed.filter { it.id != postId }
                _state.value = _state.value.copy(feed = updated)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun likePost(postId: String) {
        viewModelScope.launch {
            communityRepository.likePost(postId).onSuccess {
                // Update post in feed
                val updatedFeed = _state.value.feed.map { post ->
                    if (post.id == postId) {
                        post.copy(likeCount = post.likeCount + 1)
                    } else post
                }
                _state.value = _state.value.copy(feed = updatedFeed)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun unlikePost(postId: String) {
        viewModelScope.launch {
            communityRepository.unlikePost(postId).onSuccess {
                // Update post in feed
                val updatedFeed = _state.value.feed.map { post ->
                    if (post.id == postId && post.likeCount > 0) {
                        post.copy(likeCount = post.likeCount - 1)
                    } else post
                }
                _state.value = _state.value.copy(feed = updatedFeed)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun refreshFeed() {
        viewModelScope.launch {
            communityRepository.syncFeedFromSupabase()
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
