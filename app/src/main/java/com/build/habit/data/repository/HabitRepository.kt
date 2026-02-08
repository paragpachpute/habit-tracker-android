package com.build.habit.data.repository

import com.build.habit.data.dao.CompletionDao
import com.build.habit.data.dao.HabitDao
import com.build.habit.data.entity.Completion
import com.build.habit.data.entity.Habit
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HabitRepository(
    private val habitDao: HabitDao,
    private val completionDao: CompletionDao
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun getAllActiveHabits(): Flow<List<Habit>> = habitDao.getAllActiveHabits()

    fun getActiveHabitCount(): Flow<Int> = habitDao.getActiveHabitCount()

    suspend fun getHabitById(id: String): Habit? = habitDao.getHabitById(id)

    suspend fun createHabit(name: String, icon: String? = null) {
        val maxSortOrder = habitDao.getMaxSortOrder() ?: -1
        val habit = Habit(name = name, icon = icon, sortOrder = maxSortOrder + 1)
        habitDao.insertHabit(habit)
    }

    suspend fun updateHabit(id: String, newName: String, newIcon: String?) {
        val habit = habitDao.getHabitById(id)
        habit?.let {
            habitDao.updateHabit(it.copy(
                name = newName,
                icon = newIcon,
                lastUpdated = System.currentTimeMillis()
            ))
        }
    }

    suspend fun updateHabitName(id: String, newName: String) {
        val habit = habitDao.getHabitById(id)
        habit?.let {
            habitDao.updateHabit(it.copy(name = newName, lastUpdated = System.currentTimeMillis()))
        }
    }

    suspend fun deleteHabit(id: String) {
        habitDao.deleteHabitById(id)
    }

    suspend fun reorderHabits(habits: List<Habit>) {
        habits.forEachIndexed { index, habit ->
            habitDao.updateSortOrder(habit.id, index)
        }
    }

    fun getCompletionsForDate(date: LocalDate): Flow<List<Completion>> {
        return completionDao.getCompletionsForDate(date.format(dateFormatter))
    }

    fun getCompletionsForHabit(habitId: String): Flow<List<Completion>> {
        return completionDao.getCompletionsForHabit(habitId)
    }

    suspend fun toggleHabitCompletion(habitId: String, date: LocalDate) {
        val dateStr = date.format(dateFormatter)
        val existing = completionDao.getCompletion(habitId, dateStr)

        if (existing != null) {
            completionDao.updateCompletion(habitId, dateStr, !existing.isCompleted)
        } else {
            completionDao.insertCompletion(
                Completion(habitId = habitId, date = dateStr, isCompleted = true)
            )
        }
    }

    suspend fun setHabitCompletion(habitId: String, date: LocalDate, isCompleted: Boolean) {
        val dateStr = date.format(dateFormatter)
        val existing = completionDao.getCompletion(habitId, dateStr)

        if (existing != null) {
            completionDao.updateCompletion(habitId, dateStr, isCompleted)
        } else {
            completionDao.insertCompletion(
                Completion(habitId = habitId, date = dateStr, isCompleted = isCompleted)
            )
        }
    }

    fun getCompletionsInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Completion>> {
        return completionDao.getCompletionsInRange(
            startDate.format(dateFormatter),
            endDate.format(dateFormatter)
        )
    }

    fun getCompletedCountForHabit(habitId: String): Flow<Int> {
        return completionDao.getCompletedCountForHabit(habitId)
    }

    suspend fun getCompletedCountForDate(date: LocalDate): Int {
        return completionDao.getCompletedCountForDate(date.format(dateFormatter))
    }
}
