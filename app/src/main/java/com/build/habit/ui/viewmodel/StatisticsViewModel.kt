package com.build.habit.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.build.habit.data.entity.Completion
import com.build.habit.data.entity.Habit
import com.build.habit.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

enum class TimePeriod(val label: String, val days: Int) {
    WEEK("Week", 7),
    MONTH("Month", 30),
    YEAR("Year", 365)
}

data class DayStatus(
    val date: LocalDate,
    val isSuccessful: Boolean,
    val completionRate: Float = 0f // 0.0 to 1.0 for gradient coloring
)

data class HabitStats(
    val habit: Habit,
    val currentStreak: Int,
    val allTimeCompletionPercentage: Float,
    val totalCompletions: Int,
    val totalDays: Int
)

data class StatisticsUiState(
    val habits: List<Habit> = emptyList(),
    val selectedHabitId: String? = null,
    val selectedTimePeriod: TimePeriod = TimePeriod.MONTH,
    val heatmapData: List<DayStatus> = emptyList(),
    val selectedHabitStats: HabitStats? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    private val today = LocalDate.now()
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val _selectedHabitId = MutableStateFlow<String?>(null)
    val selectedHabitId: StateFlow<String?> = _selectedHabitId.asStateFlow()

    private val _selectedTimePeriod = MutableStateFlow(TimePeriod.MONTH)
    val selectedTimePeriod: StateFlow<TimePeriod> = _selectedTimePeriod.asStateFlow()

    val uiState: StateFlow<StatisticsUiState> = combine(
        repository.getAllActiveHabits(),
        repository.getCompletionsInRange(today.minusDays(365), today),
        _selectedHabitId,
        _selectedTimePeriod
    ) { habits, completions, selectedId, timePeriod ->
        val heatmapData = generateHeatmapData(habits, completions, selectedId, timePeriod)
        val selectedHabitStats = selectedId?.let { id ->
            calculateHabitStats(habits.find { it.id == id }, completions, timePeriod)
        }

        StatisticsUiState(
            habits = habits,
            selectedHabitId = selectedId,
            selectedTimePeriod = timePeriod,
            heatmapData = heatmapData,
            selectedHabitStats = selectedHabitStats,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState()
    )

    private fun generateHeatmapData(
        habits: List<Habit>,
        completions: List<Completion>,
        selectedHabitId: String?,
        timePeriod: TimePeriod
    ): List<DayStatus> {
        val completionsByDate = completions.groupBy { it.date }
        val daysToShow = timePeriod.days - 1

        return (0..daysToShow).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val dateStr = date.format(dateFormatter)
            val dayCompletions = completionsByDate[dateStr] ?: emptyList()

            if (selectedHabitId != null) {
                // Per-habit view - just show completed or not
                val isCompleted = dayCompletions.any { it.habitId == selectedHabitId && it.isCompleted }
                DayStatus(date = date, isSuccessful = isCompleted, completionRate = if (isCompleted) 1f else 0f)
            } else {
                // Global view - show gradient based on completion rate
                if (habits.isEmpty()) {
                    DayStatus(date = date, isSuccessful = false, completionRate = 0f)
                } else {
                    val completedCount = dayCompletions.count { it.isCompleted }
                    val completionRate = completedCount.toFloat() / habits.size
                    DayStatus(date = date, isSuccessful = completionRate >= 0.7f, completionRate = completionRate)
                }
            }
        }.reversed()
    }

    private fun calculateHabitStats(
        habit: Habit?,
        completions: List<Completion>,
        timePeriod: TimePeriod
    ): HabitStats? {
        if (habit == null) return null

        // Filter completions to only include those within the selected time period
        val periodStartDate = today.minusDays(timePeriod.days.toLong() - 1)
        val habitCompletions = completions.filter { completion ->
            completion.habitId == habit.id &&
            LocalDate.parse(completion.date).let { date ->
                !date.isBefore(periodStartDate) && !date.isAfter(today)
            }
        }
        val completedDays = habitCompletions.count { it.isCompleted }

        // Use the time period days for the completion rate calculation
        val totalDays = timePeriod.days

        val completionPercentage = (completedDays.toFloat() / totalDays) * 100

        val currentStreak = calculateHabitStreak(habit.id, completions.filter { it.habitId == habit.id })

        return HabitStats(
            habit = habit,
            currentStreak = currentStreak,
            allTimeCompletionPercentage = completionPercentage,
            totalCompletions = completedDays,
            totalDays = totalDays
        )
    }

    private fun calculateHabitStreak(habitId: String, completions: List<Completion>): Int {
        val completedDates = completions
            .filter { it.isCompleted }
            .map { LocalDate.parse(it.date) }
            .toSet()

        var streak = 0
        var date = today

        while (completedDates.contains(date)) {
            streak++
            date = date.minusDays(1)
            if (streak > 365) break
        }

        return streak
    }

    fun selectHabit(habitId: String?) {
        _selectedHabitId.value = habitId
    }

    fun selectTimePeriod(timePeriod: TimePeriod) {
        _selectedTimePeriod.value = timePeriod
    }
}
