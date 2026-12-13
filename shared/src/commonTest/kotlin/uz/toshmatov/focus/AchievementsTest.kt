package uz.toshmatov.focus

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import uz.toshmatov.focus.domain.achievement.AchievementId
import uz.toshmatov.focus.domain.achievement.AchievementProgress
import uz.toshmatov.focus.domain.achievement.evaluateAchievements
import uz.toshmatov.focus.domain.achievement.longestRun
import uz.toshmatov.focus.domain.achievement.mergeUnlocks
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AchievementsTest {
    private val utc = TimeZone.UTC
    private val day0 = LocalDate(2026, 12, 1)

    private fun session(
        n: Int,
        date: LocalDate = day0,
        status: SessionStatus = SessionStatus.COMPLETED,
        phase: SessionPhase = SessionPhase.FOCUS
    ): FocusSession {
        val at = LocalDateTime(date.year, date.month.ordinal + 1, date.day, 10, 0).toInstant(utc).toEpochMilliseconds() + n
        return FocusSession(id = "s$n", status = status, phase = phase, startedAtUtc = at, endedAtUtc = at + 25 * 60_000L)
    }

    private fun sessions(count: Int) = List(count) { session(it) }

    private fun eval(
        sessions: List<FocusSession> = emptyList(),
        completions: List<HabitCompletion> = emptyList(),
        habits: Set<String> = emptySet()
    ) = evaluateAchievements(sessions, completions, habits, utc).associateBy { it.id }

    private fun Map<AchievementId, AchievementProgress>.unlocked() = values.filter { it.unlocked }.map { it.id }.toSet()

    @Test
    fun atLeastEightAchievements() {
        assertTrue(AchievementId.entries.size >= 8)
    }

    @Test
    fun nothingUnlockedWithoutData() {
        assertTrue(eval().unlocked().isEmpty())
    }

    @Test
    fun pomodoroThresholds() {
        assertEquals(setOf(AchievementId.FIRST_POMODORO, AchievementId.FIRST_BUILDING), eval(sessions(1)).unlocked())
        assertFalse(AchievementId.POMODORO_10 in eval(sessions(9)).unlocked())
        assertTrue(AchievementId.POMODORO_10 in eval(sessions(10)).unlocked())
        assertFalse(AchievementId.POMODORO_50 in eval(sessions(49)).unlocked())
        assertTrue(AchievementId.POMODORO_50 in eval(sessions(50)).unlocked())
        assertTrue(AchievementId.POMODORO_100 in eval(sessions(100)).unlocked())
        assertEquals(49, eval(sessions(49)).getValue(AchievementId.POMODORO_50).current)
    }

    @Test
    fun breaksAndUnfinishedSessionsAreNotPomodoros() {
        val list = listOf(
            session(1, phase = SessionPhase.SHORT_BREAK),
            session(2, status = SessionStatus.ENDED_EARLY),
            session(3, status = SessionStatus.DISCARDED)
        )
        assertEquals(0, eval(list).getValue(AchievementId.FIRST_POMODORO).current)
    }

    @Test
    fun buildingsCountOnlyFinishedOnes() {
        val four = sessions(4)
        assertEquals(4, eval(four).getValue(AchievementId.BUILDINGS_5).current)
        assertFalse(AchievementId.BUILDINGS_5 in eval(four).unlocked())
        assertTrue(AchievementId.BUILDINGS_5 in eval(sessions(5)).unlocked())
    }

    @Test
    fun focusStreakUsesLongestRunOfConsecutiveDays() {
        // Days 0,1,2 then a gap, then 4,5: the longest run is 3.
        val days = listOf(0, 1, 2, 4, 5).mapIndexed { i, d -> session(i, day0.plus(DatePeriod(days = d))) }
        val result = eval(days)
        assertEquals(3, result.getValue(AchievementId.STREAK_3).current)
        assertTrue(AchievementId.STREAK_3 in result.unlocked())
        assertFalse(AchievementId.STREAK_7 in result.unlocked())
    }

    @Test
    fun severalSessionsOnOneDayAreOneStreakDay() {
        val result = eval(List(5) { session(it, day0) })
        assertEquals(1, result.getValue(AchievementId.STREAK_3).current)
    }

    @Test
    fun thirtyDayStreak() {
        val days = List(30) { session(it, day0.plus(DatePeriod(days = it))) }
        assertTrue(AchievementId.STREAK_30 in eval(days).unlocked())
        assertFalse(AchievementId.STREAK_30 in eval(days.drop(1)).unlocked())
    }

    @Test
    fun allHabitsSevenDaysNeedsEveryHabitEveryDay() {
        val habits = setOf("a", "b")
        fun done(days: Int, skipB: Int? = null) = (0 until days).flatMap { d ->
            val date = day0.plus(DatePeriod(days = d)).toString()
            listOfNotNull(HabitCompletion("a", date), if (d == skipB) null else HabitCompletion("b", date))
        }
        assertTrue(AchievementId.ALL_HABITS_7_DAYS in eval(completions = done(7), habits = habits).unlocked())
        assertFalse(AchievementId.ALL_HABITS_7_DAYS in eval(completions = done(6), habits = habits).unlocked())
        // One habit missed on day 3 breaks the run into 3 + 3 days.
        val broken = eval(completions = done(7, skipB = 3), habits = habits)
        assertEquals(3, broken.getValue(AchievementId.ALL_HABITS_7_DAYS).current)
    }

    @Test
    fun noHabitsMeansNoHabitAchievement() {
        val completions = List(10) { HabitCompletion("gone", day0.plus(DatePeriod(days = it)).toString()) }
        assertEquals(0, eval(completions = completions).getValue(AchievementId.ALL_HABITS_7_DAYS).current)
    }

    @Test
    fun longestRunHandlesEmptyAndGaps() {
        assertEquals(0, longestRun(emptySet()))
        assertEquals(1, longestRun(setOf(day0)))
        assertEquals(2, longestRun(setOf(day0, day0.plus(DatePeriod(days = 1)), day0.plus(DatePeriod(days = 5)))))
    }

    @Test
    fun unlockDatesAreSavedOnceAndNeverOverwritten() {
        val first = mergeUnlocks(eval(sessions(1)).values.toList(), emptyMap(), nowUtcMs = 1_000L)
        assertEquals(setOf(AchievementId.FIRST_POMODORO, AchievementId.FIRST_BUILDING), first.newlyUnlocked.toSet())
        assertEquals(1_000L, first.unlockedAt.getValue("FIRST_POMODORO"))

        // Later, with 10 pomodoros: only the new ones are stamped; the first keeps its original date.
        val second = mergeUnlocks(eval(sessions(10)).values.toList(), first.unlockedAt, nowUtcMs = 2_000L)
        assertEquals(listOf(AchievementId.POMODORO_10, AchievementId.BUILDINGS_5), second.newlyUnlocked)
        assertEquals(1_000L, second.unlockedAt.getValue("FIRST_POMODORO"))
        assertEquals(2_000L, second.unlockedAt.getValue("POMODORO_10"))

        // Nothing new: nothing to celebrate.
        assertTrue(mergeUnlocks(eval(sessions(10)).values.toList(), second.unlockedAt, 3_000L).newlyUnlocked.isEmpty())
    }

    @Test
    fun anUnlockStaysEvenIfTheDataLaterShrinks() {
        val stored = mergeUnlocks(eval(sessions(10)).values.toList(), emptyMap(), 1_000L).unlockedAt
        val shrunk = mergeUnlocks(eval(sessions(1)).values.toList(), stored, 2_000L)
        assertEquals(1_000L, shrunk.unlockedAt.getValue("POMODORO_10"))
        assertTrue(shrunk.newlyUnlocked.isEmpty())
    }

    @Test
    fun progressFractionIsClamped() {
        val p = AchievementProgress(AchievementId.POMODORO_10, 25)
        assertEquals(1f, p.fraction)
        assertEquals(0.5f, AchievementProgress(AchievementId.POMODORO_10, 5).fraction)
    }
}
