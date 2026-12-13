package uz.toshmatov.focus.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.platform.PlatformClock
import uz.toshmatov.focus.platform.PlatformKeyValueStorage
import uz.toshmatov.focus.platform.createPlatformClock
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage

class HabitRepositoryImpl(
    private val storage: PlatformKeyValueStorage = createPlatformKeyValueStorage(),
    private val clock: PlatformClock = createPlatformClock()
) : HabitRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val habitsState = MutableStateFlow<List<HabitItem>>(loadInitialHabits())
    private val completionsState = MutableStateFlow<List<HabitCompletion>>(loadCompletions())

    init {
        rollOverIfNewDay()
    }

    private fun today(): String =
        Instant.fromEpochMilliseconds(clock.currentTimeUtcMillis())
            .toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()

    private fun loadCompletions(): List<HabitCompletion> = try {
        storage.getString(KEY_COMPLETIONS)
            ?.takeIf { it.isNotBlank() }
            ?.let { json.decodeFromString<List<HabitCompletion>>(it) }
            ?.distinct()
            ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    private fun persistCompletions(list: List<HabitCompletion>) {
        completionsState.value = list
        try {
            storage.putString(KEY_COMPLETIONS, json.encodeToString(list))
        } catch (_: Exception) {}
    }

    /**
     * "Done today" used to stay set forever. On the first run of a new day the flags are cleared (streaks
     * untouched). Data saved before the completion log existed has no day marker: its flagged habits are
     * back-filled as done today so they keep their tree.
     */
    private fun rollOverIfNewDay() {
        val today = today()
        val last = storage.getString(KEY_LAST_DAY)
        if (last == today) return
        if (last == null) {
            val flagged = habitsState.value.filter { it.isCompletedToday }
            if (flagged.isNotEmpty()) {
                persistCompletions((completionsState.value + flagged.map { HabitCompletion(it.id, today) }).distinct())
            }
        } else if (habitsState.value.any { it.isCompletedToday }) {
            persist(habitsState.value.map { it.copy(isCompletedToday = false) })
        }
        storage.putString(KEY_LAST_DAY, today)
    }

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
            title = "Xorijiy til (Lugʻat)",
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

    override fun observeCompletions(): Flow<List<HabitCompletion>> = completionsState.asStateFlow()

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
        rollOverIfNewDay()
        val today = today()
        var nowDone: Boolean? = null
        val list = habitsState.value.map { item ->
            if (item.id == id) {
                val newStatus = !item.isCompletedToday
                nowDone = newStatus
                val newStreak = if (newStatus) item.streakDays + 1 else (item.streakDays - 1).coerceAtLeast(0)
                item.copy(isCompletedToday = newStatus, streakDays = newStreak)
            } else {
                item
            }
        }
        val entry = HabitCompletion(id, today)
        when (nowDone) {
            true -> persistCompletions((completionsState.value + entry).distinct())
            false -> persistCompletions(completionsState.value - entry)
            null -> Unit
        }
        persist(list)
    }

    override suspend fun incrementHabitStreak(id: String) {
        rollOverIfNewDay()
        val item = habitsState.value.find { it.id == id } ?: return
        if (item.isCompletedToday) return
        persistCompletions((completionsState.value + HabitCompletion(id, today())).distinct())
        persist(habitsState.value.map {
            if (it.id == id) it.copy(streakDays = it.streakDays + 1, isCompletedToday = true) else it
        })
    }

    override suspend fun resetAllHabits() {
        persistCompletions(emptyList())
        persist(createSampleHabits())
    }

    override suspend fun getAllHabits(): List<HabitItem> = habitsState.value

    override suspend fun getAllCompletions(): List<HabitCompletion> = completionsState.value

    override suspend fun replaceAll(habits: List<HabitItem>, completions: List<HabitCompletion>) {
        val done = completions.distinct()
        persistCompletions(done)
        val today = today()
        // "Done today" is derived from the completion log, never trusted from the file (it may be from another day).
        persist(habits.map { it.copy(isCompletedToday = HabitCompletion(it.id, today) in done) })
        storage.putString(KEY_LAST_DAY, today)
    }

    companion object {
        private const val KEY_HABITS = "uz.toshmatov.focus.habits"
        private const val KEY_COMPLETIONS = "uz.toshmatov.focus.habit_completions"
        private const val KEY_LAST_DAY = "uz.toshmatov.focus.habits_last_day"
    }
}
