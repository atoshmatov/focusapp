package uz.toshmatov.focus.feature.mahalla

import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.core.mvi.UiEffect
import uz.toshmatov.focus.core.mvi.UiIntent
import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.usecase.StreakCalculator

/** One card of the mahalla grid, derived from a finished focus session (nothing is stored). */
data class MahallaBuildingItem(
    val sessionId: String,
    val type: BuildingType,
    /** 1f for a completed session; 0..<1 for one ended early (unfinished construction). */
    val progress: Float,
    val focusMinutes: Int,
    val startedAtUtc: Long
) {
    val isComplete: Boolean get() = progress >= 1f
}

/** An early-ended session must have really run at least this long to become a building. */
const val MIN_EARLY_BUILDING_MINUTES = 1

/** Finished focus sessions -> buildings, newest first. Breaks and unfinished/discarded sessions are skipped. */
fun buildMahalla(sessions: List<FocusSession>): List<MahallaBuildingItem> =
    sessions
        .filter {
            it.phase == SessionPhase.FOCUS &&
                (it.status == SessionStatus.COMPLETED ||
                    (it.status == SessionStatus.ENDED_EARLY && it.ranAtLeastMinBuildingTime()))
        }
        .sortedByDescending { it.startedAtUtc }
        .map { s ->
            val plannedMin = (s.plannedDurationMs / 60_000L).toInt()
            val done = s.status == SessionStatus.COMPLETED
            val progress = if (done || s.plannedDurationMs <= 0) 1f else
                (s.calculateElapsedMs(s.endedAtUtc ?: s.startedAtUtc).toFloat() / s.plannedDurationMs)
                    .coerceIn(0f, 0.99f)
            MahallaBuildingItem(
                sessionId = s.id,
                type = BuildingType.forMinutes(plannedMin),
                progress = progress,
                focusMinutes = if (done) plannedMin else (progress * plannedMin).toInt(),
                startedAtUtc = s.startedAtUtc
            )
        }

private fun FocusSession.ranAtLeastMinBuildingTime(): Boolean =
    calculateElapsedMs(endedAtUtc ?: startedAtUtc) >= MIN_EARLY_BUILDING_MINUTES * 60_000L

/** Live habit streak in days, counted up to [today] (or yesterday, if today has nothing yet). */
fun currentHabitStreak(trees: List<MahallaTreeItem>, today: LocalDate): Int =
    StreakCalculator.currentStreak(
        trees.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }.toSet(),
        today
    )

/** One small tree in the mahalla: a habit done on a day. */
data class MahallaTreeItem(val habitId: String, val date: String) {
    val key: String get() = "$habitId|$date"
    /** Stable pick between the two tree kinds so a tree never changes look between launches. */
    val isPomegranate: Boolean get() = key.sumOf { it.code } % 2 == 0
}

/** Completion log -> trees: one per unique (habit, day) pair, newest day first. Repeats never add a tree. */
fun buildTrees(completions: List<HabitCompletion>): List<MahallaTreeItem> =
    completions
        .distinct()
        .sortedWith(compareByDescending<HabitCompletion> { it.date }.thenBy { it.habitId })
        .map { MahallaTreeItem(it.habitId, it.date) }

data class MahallaUiState(
    val buildings: List<MahallaBuildingItem> = emptyList(),
    val trees: List<MahallaTreeItem> = emptyList(),
    /** Street map of the buildings and trees; positions are stable as the mahalla grows. */
    val map: MahallaMapLayout = layoutMahalla(buildings, trees),
    /** Consecutive habit days up to today (drives the streak unlocks' progress). */
    val currentStreak: Int = 0,
    /** How run-down the mahalla looks now (NONE when the Settings switch is off). */
    val decay: DecayLevel = DecayLevel.NONE,
    /** The mahalla was run-down when last seen and is fresh now: play the revival once. */
    val justRevived: Boolean = false
) : UiState {
    /** Unlock inputs for the catalog: map counts plus today's live streak. */
    val decorProgress: DecorProgress get() = map.progress.copy(currentStreak = currentStreak)
    val treeCount: Int get() = trees.size
    private val completed get() = buildings.filter { it.isComplete }
    val completedCount: Int get() = completed.size
    val totalFocusMinutes: Int get() = buildings.sumOf { it.focusMinutes }
    fun countOf(type: BuildingType): Int = completed.count { it.type == type }
}

sealed interface MahallaIntent : UiIntent {
    data object RevivalShown : MahallaIntent
}
sealed interface MahallaEffect : UiEffect
