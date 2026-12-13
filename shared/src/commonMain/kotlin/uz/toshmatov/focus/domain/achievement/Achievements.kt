package uz.toshmatov.focus.domain.achievement

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.feature.mahalla.buildMahalla

/** What an achievement counts. */
enum class AchievementMetric { POMODOROS, BUILDINGS, FOCUS_STREAK_DAYS, PERFECT_HABIT_DAYS }

/** The mahalla achievements. [target] is the value of [metric] at which one unlocks. */
enum class AchievementId(val metric: AchievementMetric, val target: Int) {
    FIRST_POMODORO(AchievementMetric.POMODOROS, 1),
    POMODORO_10(AchievementMetric.POMODOROS, 10),
    POMODORO_50(AchievementMetric.POMODOROS, 50),
    POMODORO_100(AchievementMetric.POMODOROS, 100),
    STREAK_3(AchievementMetric.FOCUS_STREAK_DAYS, 3),
    STREAK_7(AchievementMetric.FOCUS_STREAK_DAYS, 7),
    STREAK_30(AchievementMetric.FOCUS_STREAK_DAYS, 30),
    FIRST_BUILDING(AchievementMetric.BUILDINGS, 1),
    BUILDINGS_5(AchievementMetric.BUILDINGS, 5),
    ALL_HABITS_7_DAYS(AchievementMetric.PERFECT_HABIT_DAYS, 7)
}

/** [current] is the raw metric (it may exceed the target); [fraction] is clamped to 0..1. */
data class AchievementProgress(val id: AchievementId, val current: Int) {
    val target: Int get() = id.target
    val unlocked: Boolean get() = current >= target
    val fraction: Float get() = (current.toFloat() / target).coerceIn(0f, 1f)
}

/**
 * Every achievement's progress, derived from the data only (nothing here is stored).
 *
 * - Pomodoros: finished focus sessions. Buildings: finished buildings of the mahalla.
 * - Focus streak: the longest run ever of consecutive days with focus, so an unlocked streak never "un-unlocks".
 * - All habits: the longest run of consecutive days on which every current habit ([habitIds]) was done.
 */
fun evaluateAchievements(
    sessions: List<FocusSession>,
    completions: List<HabitCompletion>,
    habitIds: Set<String>,
    zone: TimeZone
): List<AchievementProgress> {
    val pomodoros = sessions.count { it.phase == SessionPhase.FOCUS && it.status == SessionStatus.COMPLETED }
    val buildings = buildMahalla(sessions)
    val builtCount = buildings.count { it.isComplete }
    val focusDays = buildings.map { Instant.fromEpochMilliseconds(it.startedAtUtc).toLocalDateTime(zone).date }.toSet()
    val metrics = mapOf(
        AchievementMetric.POMODOROS to pomodoros,
        AchievementMetric.BUILDINGS to builtCount,
        AchievementMetric.FOCUS_STREAK_DAYS to longestRun(focusDays),
        AchievementMetric.PERFECT_HABIT_DAYS to longestRun(perfectHabitDays(completions, habitIds))
    )
    return AchievementId.entries.map { AchievementProgress(it, metrics.getValue(it.metric)) }
}

/** Days on which every habit in [habitIds] has a completion. Empty when there are no habits. */
internal fun perfectHabitDays(completions: List<HabitCompletion>, habitIds: Set<String>): Set<LocalDate> {
    if (habitIds.isEmpty()) return emptySet()
    return completions
        .filter { it.habitId in habitIds }
        .groupBy({ it.date }, { it.habitId })
        .filterValues { it.toSet().containsAll(habitIds) }
        .keys
        .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
        .toSet()
}

/** Length of the longest run of consecutive calendar days in [days]. */
internal fun longestRun(days: Set<LocalDate>): Int {
    var best = 0
    for (day in days) {
        if (day.minus(DatePeriod(days = 1)) in days) continue // not the start of a run
        var length = 1
        var next = day
        while (true) {
            next = LocalDate.fromEpochDays(next.toEpochDays() + 1)
            if (next !in days) break
            length++
        }
        best = maxOf(best, length)
    }
    return best
}

/** The result of one evaluation merged with the stored unlock dates. */
data class UnlockMerge(
    /** achievement name -> unlock time (UTC ms); only grows. */
    val unlockedAt: Map<String, Long>,
    /** Unlocked by this evaluation, in the enum order. */
    val newlyUnlocked: List<AchievementId>
)

/** Stores the date of every achievement that has become unlocked and keeps the dates of the earlier ones. */
fun mergeUnlocks(progress: List<AchievementProgress>, stored: Map<String, Long>, nowUtcMs: Long): UnlockMerge {
    val fresh = progress.filter { it.unlocked && it.id.name !in stored }.map { it.id }
    return UnlockMerge(stored + fresh.associate { it.name to nowUtcMs }, fresh)
}
