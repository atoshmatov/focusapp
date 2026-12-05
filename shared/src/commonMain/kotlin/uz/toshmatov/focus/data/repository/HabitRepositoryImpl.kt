package uz.toshmatov.focus.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.platform.PlatformKeyValueStorage
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage

class HabitRepositoryImpl(
    private val storage: PlatformKeyValueStorage = createPlatformKeyValueStorage()
) : HabitRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val habitsState = MutableStateFlow<List<HabitItem>>(loadInitialHabits())

    private fun loadInitialHabits(): List<HabitItem> {
        return try {
            val savedJson = storage.getString(KEY_HABITS)
            if (!savedJson.isNullOrBlank()) {
                json.decodeFromString<List<HabitItem>>(savedJson)
            } else {
                createSampleHabits()
            }
        } catch (_: Exception) {
            createSampleHabits()
        }
    }

    private fun persist(habits: List<HabitItem>) {
        habitsState.value = habits
        try {
            storage.putString(KEY_HABITS, json.encodeToString(habits))
        } catch (_: Exception) {}
    }

    private fun createSampleHabits(): List<HabitItem> = listOf(
        HabitItem(
            id = "habit-1",
            title = "Kitob mutolaasi",
            type = uz.toshmatov.focus.domain.model.HabitType.FOCUS,
            durationMinutes = 20,
            scheduledTime = "09:00",
            streakDays = 5,
            isCompletedToday = false,
            iconType = "book"
        ),
        HabitItem(
            id = "habit-2",
            title = "Chuqur kod yozish",
            type = uz.toshmatov.focus.domain.model.HabitType.FOCUS,
            durationMinutes = 45,
            scheduledTime = "14:00",
            streakDays = 12,
            isCompletedToday = false,
            iconType = "code"
        ),
        HabitItem(
            id = "habit-3",
            title = "Xorijiy til (Lug'at)",
            type = uz.toshmatov.focus.domain.model.HabitType.FOCUS,
            durationMinutes = 25,
            scheduledTime = "20:00",
            streakDays = 7,
            isCompletedToday = false,
            iconType = "globe"
        ),
        HabitItem(
            id = "habit-4",
            title = "Kunlik reja & sarhisob",
            type = uz.toshmatov.focus.domain.model.HabitType.TODO,
            durationMinutes = 10,
            scheduledTime = "21:30",
            streakDays = 3,
            isCompletedToday = false,
            iconType = "sparkle"
        )
    )

    override fun observeHabits(): Flow<List<HabitItem>> = habitsState.asStateFlow()

    override suspend fun getHabitById(id: String): HabitItem? {
        return habitsState.value.find { it.id == id }
    }

    override suspend fun saveHabit(habit: HabitItem) {
        val list = habitsState.value.toMutableList()
        val index = list.indexOfFirst { it.id == habit.id }
        if (index >= 0) {
            list[index] = habit
        } else {
            list.add(0, habit)
        }
        persist(list)
    }

    override suspend fun deleteHabit(id: String) {
        val list = habitsState.value.filterNot { it.id == id }
        persist(list)
    }

    override suspend fun toggleHabitCompleted(id: String) {
        val list = habitsState.value.map { item ->
            if (item.id == id) {
                val newStatus = !item.isCompletedToday
                val newStreak = if (newStatus) item.streakDays + 1 else (item.streakDays - 1).coerceAtLeast(0)
                item.copy(isCompletedToday = newStatus, streakDays = newStreak)
            } else {
                item
            }
        }
        persist(list)
    }

    override suspend fun incrementHabitStreak(id: String) {
        val list = habitsState.value.map { item ->
            if (item.id == id) {
                item.copy(streakDays = item.streakDays + 1, isCompletedToday = true)
            } else {
                item
            }
        }
        persist(list)
    }

    override suspend fun resetAllHabits() {
        persist(createSampleHabits())
    }

    companion object {
        private const val KEY_HABITS = "uz.toshmatov.focus.habits"
    }
}
