package uz.toshmatov.focus.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem

interface HabitRepository {
    fun observeHabits(): Flow<List<HabitItem>>
    /** Habit completion history (habitId + day); one entry per habit per day. Feeds the mahalla trees. */
    fun observeCompletions(): Flow<List<HabitCompletion>>
    suspend fun getHabitById(id: String): HabitItem?
    suspend fun saveHabit(habit: HabitItem)
    suspend fun deleteHabit(id: String)
    suspend fun toggleHabitCompleted(id: String)
    /** Marks the habit done today (streak +1, one tree). No-op if it is already done today. */
    suspend fun incrementHabitStreak(id: String)
    suspend fun resetAllHabits()
    suspend fun getAllHabits(): List<HabitItem>
    suspend fun getAllCompletions(): List<HabitCompletion>
    /** Backup restore: habits and completion history become exactly the given ones. */
    suspend fun replaceAll(habits: List<HabitItem>, completions: List<HabitCompletion>)
}
