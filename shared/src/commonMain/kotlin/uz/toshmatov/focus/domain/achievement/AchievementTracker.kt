package uz.toshmatov.focus.domain.achievement

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.platform.PlatformClock
import uz.toshmatov.focus.platform.PlatformKeyValueStorage

data class AchievementItem(val progress: AchievementProgress, val unlockedAtUtc: Long?) {
    val id: AchievementId get() = progress.id
}

data class AchievementsState(
    val items: List<AchievementItem> = emptyList(),
    /** Unlocked since the last [AchievementTracker.dismissBanner]; the congratulation banner shows these. */
    val banner: List<AchievementId> = emptyList()
) {
    val unlockedCount: Int get() = items.count { it.unlockedAtUtc != null }
}

/**
 * Keeps the achievements up to date while the app UI lives (same lifetime as ReminderCoordinator): every change
 * of the sessions or habits re-evaluates them, stores the date of each new unlock and raises the banner.
 */
class AchievementTracker(
    private val sessionRepository: SessionRepository,
    private val habitRepository: HabitRepository,
    private val clock: PlatformClock,
    private val storage: PlatformKeyValueStorage,
    private val zone: TimeZone = TimeZone.currentSystemDefault()
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = MapSerializer(String.serializer(), Long.serializer())
    private val _state = MutableStateFlow(AchievementsState())
    val state: StateFlow<AchievementsState> = _state.asStateFlow()

    fun start(scope: CoroutineScope): Job = scope.launch {
        combine(
            sessionRepository.observeSessionHistory(),
            habitRepository.observeCompletions(),
            habitRepository.observeHabits()
        ) { sessions, completions, habits ->
            evaluateAchievements(sessions, completions, habits.map { it.id }.toSet(), zone)
        }.collect { progress ->
            val merge = mergeUnlocks(progress, load(), clock.currentTimeUtcMillis())
            if (merge.newlyUnlocked.isNotEmpty()) save(merge.unlockedAt)
            _state.update { old ->
                AchievementsState(
                    items = progress.map { AchievementItem(it, merge.unlockedAt[it.id.name]) },
                    banner = (old.banner + merge.newlyUnlocked).distinct()
                )
            }
        }
    }

    fun dismissBanner() = _state.update { it.copy(banner = emptyList()) }

    /** Forgets every unlock date (used by "clear all data"). */
    fun reset() {
        storage.remove(KEY_UNLOCKED)
        _state.value = AchievementsState()
    }

    private fun load(): Map<String, Long> = runCatching {
        storage.getString(KEY_UNLOCKED)?.let { json.decodeFromString(serializer, it) }
    }.getOrNull().orEmpty()

    private fun save(map: Map<String, Long>) {
        runCatching { storage.putString(KEY_UNLOCKED, json.encodeToString(serializer, map)) }
    }

    private companion object {
        const val KEY_UNLOCKED = "achievements_unlocked_v1"
    }
}
