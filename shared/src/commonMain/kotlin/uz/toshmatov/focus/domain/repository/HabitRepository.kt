package uz.toshmatov.focus.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.HabitItem

interface HabitRepository {
    fun observeHabits(): Flow<List<HabitItem>>
    suspend fun getHabitById(id: String): HabitItem?
    suspend fun saveHabit(habit: HabitItem)
    suspend fun deleteHabit(id: String)
    suspend fun toggleHabitCompleted(id: String)
    suspend fun incrementHabitStreak(id: String)
    suspend fun resetAllHabits()
}
