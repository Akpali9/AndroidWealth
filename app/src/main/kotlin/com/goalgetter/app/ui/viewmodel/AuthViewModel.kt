package com.goalgetter.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goalgetter.app.data.repository.AuthRepository
import com.goalgetter.app.data.repository.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: AuthUser? = null,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            _state.value = _state.value.copy(
                isLoggedIn = user != null,
                currentUser = user
            )
        }
    }

    fun signUp(email: String, password: String, displayName: String?) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            authRepository.signUp(email, password, displayName).onSuccess { user ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    currentUser = user
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message ?: "Sign up failed"
                )
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            authRepository.signIn(email, password).onSuccess { user ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    currentUser = user
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message ?: "Sign in failed"
                )
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut().onSuccess {
                _state.value = _state.value.copy(
                    isLoggedIn = false,
                    currentUser = null
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.message ?: "Sign out failed"
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
