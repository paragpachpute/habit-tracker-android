package com.build.habit.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.build.habit.data.entity.Completion
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {
    @Query("SELECT * FROM completions WHERE date = :date")
    fun getCompletionsForDate(date: String): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY date DESC")
    fun getCompletionsForHabit(habitId: String): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun getCompletion(habitId: String, date: String): Completion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: Completion)

    @Query("UPDATE completions SET isCompleted = :isCompleted, lastUpdated = :lastUpdated WHERE habitId = :habitId AND date = :date")
    suspend fun updateCompletion(habitId: String, date: String, isCompleted: Boolean, lastUpdated: Long = System.currentTimeMillis())

    @Query("SELECT * FROM completions WHERE date BETWEEN :startDate AND :endDate")
    fun getCompletionsInRange(startDate: String, endDate: String): Flow<List<Completion>>

    @Query("SELECT COUNT(*) FROM completions WHERE habitId = :habitId AND isCompleted = 1")
    fun getCompletedCountForHabit(habitId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM completions WHERE date = :date AND isCompleted = 1")
    suspend fun getCompletedCountForDate(date: String): Int

    @Query("DELETE FROM completions WHERE habitId = :habitId")
    suspend fun deleteCompletionsForHabit(habitId: String)
}
