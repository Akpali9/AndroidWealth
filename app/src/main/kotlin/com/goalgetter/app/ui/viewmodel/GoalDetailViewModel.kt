package com.goalgetter.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goalgetter.app.data.model.Goal
import com.goalgetter.app.data.model.GoalProgress
import com.goalgetter.app.data.repository.GoalProgressRepository
import com.goalgetter.app.data.repository.GoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GoalDetailState(
    val goal: Goal? = null,
    val progressList: List<GoalProgress> = emptyList(),
    val weeklyProgress: List<GoalProgress> = emptyList(),
    val dailyProgress: Map<Long, GoalProgress?> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class GoalDetailViewModel(
    private val goalRepository: GoalRepository,
    private val progressRepository: GoalProgressRepository,
    private val goalId: String
) : ViewModel() {
    private val _state = MutableStateFlow(GoalDetailState())
    val state: StateFlow<GoalDetailState> = _state.asStateFlow()

    init {
        loadGoalDetails()
    }

    private fun loadGoalDetails() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            
            goalRepository.getGoal(goalId)?.let { goal ->
                _state.value = _state.value.copy(goal = goal)
                
                progressRepository.getGoalProgress(goalId).collect { progress ->
                    _state.value = _state.value.copy(
                        progressList = progress,
                        isLoading = false
                    )
                }
            } ?: run {
                _state.value = _state.value.copy(
                    error = "Goal not found",
                    isLoading = false
                )
            }
        }
    }

    fun loadWeeklyProgress(startDate: Long, endDate: Long) {
        viewModelScope.launch {
            progressRepository.getGoalProgressInRange(goalId, startDate, endDate)
                .collect { progress ->
                    _state.value = _state.value.copy(weeklyProgress = progress)
                }
        }
    }

    fun logProgress(
        date: Long,
        value: Double? = null,
        notes: String? = null,
        completed: Boolean = false
    ) {
        viewModelScope.launch {
            progressRepository.logProgress(
                goalId = goalId,
                date = date,
                value = value,
                notes = notes,
                completed = completed
            ).onSuccess { progress ->
                val currentDailyProgress = _state.value.dailyProgress.toMutableMap()
                currentDailyProgress[date] = progress
                _state.value = _state.value.copy(dailyProgress = currentDailyProgress)
                
                // Update current value in goal
                _state.value.goal?.let { goal ->
                    val updatedGoal = goal.copy(
                        currentValue = (goal.currentValue ?: 0.0) + (value ?: 0.0)
                    )
                    goalRepository.updateGoal(updatedGoal)
                }
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun deleteProgress(progressId: String) {
        viewModelScope.launch {
            progressRepository.deleteProgress(progressId).onSuccess {
                val updated = _state.value.progressList.filter { it.id != progressId }
                _state.value = _state.value.copy(progressList = updated)
            }.onFailure { error ->
                _state.value = _state.value.copy(error = error.message)
            }
        }
    }

    fun refreshProgress() {
        loadGoalDetails()
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
