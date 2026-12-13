package uz.toshmatov.focus

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getCalendarStrings
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.usecase.CalendarBuilder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalendarStatsTest {
    private val tashkent = TimeZone.of("Asia/Tashkent") // UTC+5, no DST
    private val habits = listOf(HabitItem("a", "Read"), HabitItem("b", "Run"))

    private fun at(date: String, hour: Int = 12, tz: TimeZone = tashkent): Long =
        LocalDate.parse(date).atStartOfDayIn(tz).toEpochMilliseconds() + hour * 3_600_000L

    private fun session(startedAt: Long, minutes: Int = 25) = FocusSession(
        id = "s$startedAt",
        status = SessionStatus.COMPLETED,
        startedAtUtc = startedAt,
        plannedDurationMs = minutes * 60_000L
    )

    @Test
    fun monthBoundariesAndLeadingBlanks() {
        val now = at("2026-12-13")
        val dec = CalendarBuilder.build(2026, 12, emptyList(), emptyList(), habits, now, tashkent)
        assertEquals(31, dec.days.size)
        assertEquals(1, dec.leadingBlankDays) // 1 Dec 2026 is a Tuesday
        assertTrue(dec.isCurrentMonth)
        assertTrue(dec.days[13].isFuture) // 14 Dec
        val feb = CalendarBuilder.build(2024, 2, emptyList(), emptyList(), habits, now, tashkent)
        assertEquals(29, feb.days.size) // leap year
        assertEquals(3, feb.leadingBlankDays) // 1 Feb 2024 is a Thursday
    }

    @Test
    fun sessionNearMidnightBelongsToLocalDay() {
        // 2026-11-30 20:00 UTC = 2026-12-01 01:00 in Tashkent -> December, not November.
        val started = LocalDate.parse("2026-11-30").atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds() + 20 * 3_600_000L
        val now = at("2026-12-13")
        val dec = CalendarBuilder.build(2026, 12, listOf(session(started)), emptyList(), habits, now, tashkent)
        val nov = CalendarBuilder.build(2026, 11, listOf(session(started)), emptyList(), habits, now, tashkent)
        assertEquals(25, dec.days.first().focusMinutes)
        assertEquals(1, dec.days.first().pomodoroCount)
        assertEquals(0, nov.days.last().focusMinutes)
        // Same instant seen from UTC lands in November.
        val novUtc = CalendarBuilder.build(2026, 11, listOf(session(started)), emptyList(), habits, now, TimeZone.UTC)
        assertEquals(25, novUtc.days.last().focusMinutes)
    }

    @Test
    fun intensityIsShareOfHabitsAndTitlesListed() {
        val now = at("2026-12-13")
        val completions = listOf(
            HabitCompletion("a", "2026-12-05"),
            HabitCompletion("a", "2026-12-06"), HabitCompletion("b", "2026-12-06"),
            HabitCompletion("gone", "2026-12-07") // deleted habit is ignored
        )
        val cal = CalendarBuilder.build(2026, 12, emptyList(), completions, habits, now, tashkent)
        assertEquals(0.5f, cal.days[4].intensity)
        assertEquals(1f, cal.days[5].intensity)
        assertEquals(listOf("Read", "Run"), cal.days[5].completedHabitTitles)
        assertEquals(0f, cal.days[6].intensity)
        assertTrue(cal.days[12].isToday)
    }

    @Test
    fun summariesUseElapsedDaysAndBestStreak() {
        val now = at("2026-12-13")
        val sessions = listOf("2026-12-09", "2026-12-10", "2026-12-11", "2026-12-13").map { session(at(it), 30) }
        val cal = CalendarBuilder.build(2026, 12, sessions, emptyList(), habits, now, tashkent)
        assertEquals(120, cal.monthSummary.totalFocusMinutes)
        assertEquals(3, cal.monthSummary.bestStreakDays)
        assertEquals(120 / 13, cal.monthSummary.averageFocusMinutesPerDay) // 13 elapsed days, not 31
        assertEquals(120, cal.weekSummary.totalFocusMinutes)
        assertEquals(120 / 7, cal.weekSummary.averageFocusMinutesPerDay)
    }

    @Test
    fun calendarStringsHaveTwelveMonthsInEveryLanguage() {
        listOf(
            getCalendarStrings(AppLanguage.UZ), getCalendarStrings(AppLanguage.UZ, true),
            getCalendarStrings(AppLanguage.RU), getCalendarStrings(AppLanguage.EN)
        ).forEach {
            assertEquals(12, it.monthNames.size)
            assertEquals(12, it.monthNamesOf.size)
        }
    }
}
