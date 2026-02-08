package com.build.habit.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.build.habit.data.entity.Habit
import com.build.habit.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HabitWithCompletion(
    val habit: Habit,
    val isCompletedToday: Boolean
)

data class DailyTrackerUiState(
    val habits: List<HabitWithCompletion> = emptyList(),
    val globalStreak: Int = 0,
    val todayProgress: Float = 0f,
    val selectedDate: LocalDate = LocalDate.now(),
    val canNavigateForward: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class DailyTrackerViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    private val today = LocalDate.now()
    private val _selectedDate = MutableStateFlow(today)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DailyTrackerUiState> = _selectedDate.flatMapLatest { selectedDate ->
        combine(
            repository.getAllActiveHabits(),
            repository.getCompletionsForDate(selectedDate)
        ) { habits, completions ->
            val completionMap = completions.associate { it.habitId to it.isCompleted }

            val habitsWithCompletions = habits.map { habit ->
                HabitWithCompletion(
                    habit = habit,
                    isCompletedToday = completionMap[habit.id] == true
                )
            }

            val completedCount = habitsWithCompletions.count { it.isCompletedToday }
            val totalCount = habits.size
            val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

            DailyTrackerUiState(
                habits = habitsWithCompletions,
                globalStreak = calculateGlobalStreak(),
                todayProgress = progress,
                selectedDate = selectedDate,
                canNavigateForward = selectedDate.isBefore(today),
                isLoading = false
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyTrackerUiState()
    )

    private suspend fun calculateGlobalStreak(): Int {
        var streak = 0
        var date = today.minusDays(1) // Start from yesterday since today is in progress

        val habitList = repository.getAllActiveHabits().first()
        val totalHabits = habitList.size

        if (totalHabits == 0) return 0

        while (true) {
            val completedHabits = repository.getCompletedCountForDate(date)
            val successRate = completedHabits.toFloat() / totalHabits

            if (successRate >= 0.7f) {
                streak++
                date = date.minusDays(1)
            } else {
                break
            }
        }

        return streak
    }

    fun navigateToPreviousDay() {
        _selectedDate.value = _selectedDate.value.minusDays(1)
    }

    fun navigateToNextDay() {
        val nextDate = _selectedDate.value.plusDays(1)
        if (!nextDate.isAfter(today)) {
            _selectedDate.value = nextDate
        }
    }

    fun navigateToToday() {
        _selectedDate.value = today
    }

    fun reorderHabits(habits: List<Habit>) {
        viewModelScope.launch {
            repository.reorderHabits(habits)
        }
    }

    fun toggleHabitCompletion(habitId: String) {
        viewModelScope.launch {
            repository.toggleHabitCompletion(habitId, _selectedDate.value)
        }
    }
}
