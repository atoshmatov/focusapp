package uz.toshmatov.focus

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.usecase.Celebration
import uz.toshmatov.focus.domain.usecase.CelebrationPlanner
import uz.toshmatov.focus.domain.usecase.SHIELD_MAX
import uz.toshmatov.focus.domain.usecase.StreakShield
import uz.toshmatov.focus.domain.usecase.focusDaysOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StreakShieldTest {
    private val start = LocalDate(2026, 11, 1)
    private fun d(offset: Int) = start.plus(DatePeriod(days = offset))
    private fun days(vararg offsets: Int) = offsets.map { d(it) }.toSet()
    private fun run(from: Int, to: Int) = (from..to).toSet().map { d(it) }.toSet()

    @Test
    fun noHistoryIsEmpty() {
        assertEquals(0, StreakShield.compute(emptySet(), d(0)).streak)
    }

    @Test
    fun sevenDaysEarnOneShield() {
        val s = StreakShield.compute(run(0, 6), d(6))
        assertEquals(7, s.streak)
        assertEquals(1, s.shields)
    }

    @Test
    fun oneMissedDayIsForgivenWhenShieldBanked() {
        // days 0..6 focus (shield earned), day 7 missed, day 8 focus
        val s = StreakShield.compute(run(0, 6) + days(8), d(8))
        assertEquals(8, s.streak)
        assertEquals(0, s.shields)
        assertEquals(listOf(d(7)), s.spentDays)
    }

    @Test
    fun missedYesterdayWithOpenTodayIsForgivenNow() {
        val s = StreakShield.compute(run(0, 6), d(8))
        assertEquals(7, s.streak)
        assertEquals(listOf(d(7)), s.spentDays)
        assertEquals(1, s.trailingShieldDays)
        assertEquals(0, s.shields)
    }

    @Test
    fun twoMissedDaysBreakEvenWithShield() {
        val s = StreakShield.compute(run(0, 6) + days(9), d(9))
        assertEquals(1, s.streak)
        assertTrue(s.spentDays.isEmpty())
        assertEquals(1, s.shields)
    }

    @Test
    fun twoMissedDaysAndOpenTodayBreak() {
        // 0..6 focus, 7 and 8 missed, today = 9 still open
        val s = StreakShield.compute(run(0, 6), d(9))
        assertEquals(0, s.streak)
    }

    @Test
    fun missedDayWithoutShieldBreaks() {
        val s = StreakShield.compute(run(0, 2) + days(4), d(4))
        assertEquals(1, s.streak)
        assertTrue(s.spentDays.isEmpty())
    }

    @Test
    fun shieldsCapAtMax() {
        val s = StreakShield.compute(run(0, 20), d(20))
        assertEquals(21, s.streak)
        assertEquals(SHIELD_MAX, s.shields)
        val more = StreakShield.compute(run(0, 27), d(27))
        assertEquals(SHIELD_MAX, more.shields)
    }

    @Test
    fun openTodayDoesNotBreakStreak() {
        val s = StreakShield.compute(run(0, 2), d(3))
        assertEquals(3, s.streak)
    }

    @Test
    fun clockInjectedDaysFollowTheZone() {
        val clock = FakePlatformClock(currentUtc = 1_732_900_000_000L)
        fun at(offsetDays: Int) = clock.currentUtc - offsetDays * 86_400_000L
        val sessions = listOf(0, 1).map {
            FocusSession(id = "s$it", status = SessionStatus.COMPLETED, startedAtUtc = at(it), endedAtUtc = at(it) + 25 * 60_000L)
        }
        assertEquals(2, focusDaysOf(sessions, clock.currentUtc, TimeZone.UTC).size)
    }

    private val prefs = UserPreferences(dailyGoalMinutes = 60)

    @Test
    fun goalCelebratedOncePerDay() {
        val shield = StreakShield.compute(run(0, 0), d(0))
        val first = CelebrationPlanner.next(d(0), 60, 60, shield, prefs)
        assertEquals(Celebration.GoalReached, first)
        val after = CelebrationPlanner.markShown(first!!, d(0), shield, prefs)
        assertNull(CelebrationPlanner.next(d(0), 90, 60, shield, after))
        assertEquals(Celebration.GoalReached, CelebrationPlanner.next(d(1), 60, 60, StreakShield.compute(run(0, 1), d(1)), after))
    }

    @Test
    fun goalNotReachedNoCelebration() {
        assertNull(CelebrationPlanner.next(d(0), 59, 60, StreakShield.compute(run(0, 0), d(0)), prefs))
    }

    @Test
    fun milestoneOnlyOnTheDayItIsReachedAndOnlyOnce() {
        val shield = StreakShield.compute(run(0, 2), d(2))
        val c = CelebrationPlanner.next(d(2), 10, 60, shield, prefs)
        assertEquals(Celebration.StreakMilestone(3), c)
        val after = CelebrationPlanner.markShown(c!!, d(2), shield, prefs)
        assertNull(CelebrationPlanner.next(d(2), 10, 60, shield, after))
        // Streak is 3 but today has no focus yet: no milestone.
        assertNull(CelebrationPlanner.next(d(3), 0, 60, StreakShield.compute(run(0, 2), d(3)), prefs))
    }

    @Test
    fun shieldSavedNoticeShownOnce() {
        val shield = StreakShield.compute(run(0, 6), d(8))
        val c = CelebrationPlanner.next(d(8), 0, 60, shield, prefs)
        assertEquals(Celebration.ShieldSaved, c)
        val after = CelebrationPlanner.markShown(c!!, d(8), shield, prefs)
        assertNull(CelebrationPlanner.next(d(8), 0, 60, shield, after))
    }

    @Test
    fun oldShieldDayIsNotNews() {
        val shield = StreakShield.compute(run(0, 6) + days(8), d(8))
        assertNull(CelebrationPlanner.next(d(12), 0, 60, shield, prefs))
    }
}
