package com.goalgetter.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goalgetter.app.data.model.Goal
import com.goalgetter.app.data.repository.GoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class GoalState(
    val goals: List<Goal> = emptyList(),
    val filteredGoals: List<Goal> = emptyList(),
    val selectedGoal: Goal? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val filterCategory: String? = null,
    val filterStatus: String? = null
)

class GoalViewModel(
    private val goalRepository: GoalRepository,
    private val userId: String
) : ViewModel() {
    private val _state = MutableStateFlow(GoalState())
    val state: StateFlow<GoalState> = _state.asStateFlow()

    init {
        loadGoals()
    }

    private fun loadGoals() {
        viewModelScope.launch {
            goalRepository.getUserGoals(userId)
                .distinctUntilChanged()
                .collect { goals ->
                    val filtered = applyFilters(goals)
                    _state.value = _state.value.copy(
                        goals = goals,
                        filteredGoals = filtered
                    )
                }
        }
    }

    fun createGoal(
        title: String,
        description: String?,
        category: String,
        trackingType: String,
        targetValue: Double?,
        unit: String?,
        endDate: Long?,
        isPublic: Boolean
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            goalRepository.createGoal(
                userId = userId,
                title = title,
                description = description,
                category = category,
                trackingType = trackingType,
                targetValue = targetValue,
                unit = unit,
                endDate = endDate,
                isPublic = isPublic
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

    fun updateGoal(goal: Goal) {
        viewModelScope.launch {
            goalRepository.updateGoal(goal).onSuccess {
                _state.value = _state.value.copy(selectedGoal = it)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            goalRepository.deleteGoal(goalId).onSuccess {
                _state.value = _state.value.copy(selectedGoal = null)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun completeGoal(goalId: String) {
        viewModelScope.launch {
            goalRepository.completeGoal(goalId).onSuccess {
                _state.value = _state.value.copy(selectedGoal = it)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun selectGoal(goalId: String) {
        viewModelScope.launch {
            val goal = goalRepository.getGoal(goalId)
            _state.value = _state.value.copy(selectedGoal = goal)
        }
    }

    fun setFilterCategory(category: String?) {
        _state.value = _state.value.copy(filterCategory = category)
        val filtered = applyFilters(_state.value.goals)
        _state.value = _state.value.copy(filteredGoals = filtered)
    }

    fun setFilterStatus(status: String?) {
        _state.value = _state.value.copy(filterStatus = status)
        val filtered = applyFilters(_state.value.goals)
        _state.value = _state.value.copy(filteredGoals = filtered)
    }

    private fun applyFilters(goals: List<Goal>): List<Goal> {
        var filtered = goals

        _state.value.filterCategory?.let { category ->
            filtered = filtered.filter { it.category == category }
        }

        _state.value.filterStatus?.let { status ->
            filtered = filtered.filter { it.status == status }
        }

        return filtered
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun syncGoals() {
        viewModelScope.launch {
            goalRepository.syncGoalsFromSupabase(userId)
            goalRepository.syncUnsyncedGoals(userId)
        }
    }
}
