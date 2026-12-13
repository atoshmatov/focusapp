package uz.toshmatov.focus

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.feature.mahalla.DecayLevel
import uz.toshmatov.focus.feature.mahalla.daysSinceLastFocus
import uz.toshmatov.focus.feature.mahalla.decayLevelFor
import uz.toshmatov.focus.feature.mahalla.mahallaDecay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MahallaDecayTest {
    private val utc = TimeZone.UTC
    private val today = LocalDate(2026, 12, 13)

    private fun session(date: LocalDate, hour: Int = 10, status: SessionStatus = SessionStatus.COMPLETED, phase: SessionPhase = SessionPhase.FOCUS): FocusSession {
        val at = LocalDateTime(date.year, date.month.ordinal + 1, date.day, hour, 0).toInstant(utc).toEpochMilliseconds()
        return FocusSession(id = "s$at", status = status, phase = phase, startedAtUtc = at, endedAtUtc = at + 25 * 60_000L)
    }

    @Test
    fun boundariesAreGraceThenFadedThenOvergrown() {
        assertEquals(DecayLevel.NONE, decayLevelFor(0))
        assertEquals(DecayLevel.NONE, decayLevelFor(1))
        assertEquals(DecayLevel.NONE, decayLevelFor(2))
        assertEquals(DecayLevel.FADED, decayLevelFor(3))
        assertEquals(DecayLevel.FADED, decayLevelFor(5))
        assertEquals(DecayLevel.OVERGROWN, decayLevelFor(6))
        assertEquals(DecayLevel.OVERGROWN, decayLevelFor(10))
        assertEquals(DecayLevel.OVERGROWN, decayLevelFor(400))
    }

    @Test
    fun neverFocusedNeverDecays() {
        assertNull(daysSinceLastFocus(emptyList(), today, utc))
        assertEquals(DecayLevel.NONE, decayLevelFor(null))
        assertEquals(DecayLevel.NONE, mahallaDecay(emptyList(), today, utc))
    }

    @Test
    fun daysCountCalendarDaysFromLastCompletedFocus() {
        val sessions = listOf(session(LocalDate(2026, 12, 1)), session(LocalDate(2026, 12, 9), hour = 23))
        assertEquals(4, daysSinceLastFocus(sessions, today, utc))
        assertEquals(DecayLevel.FADED, mahallaDecay(sessions, today, utc))
        // Late evening last time still counts as that day, not "less than 3 x 24h".
        assertEquals(0, daysSinceLastFocus(listOf(session(today, hour = 0)), today, utc))
    }

    @Test
    fun onlyFinishedFocusCounts() {
        val sessions = listOf(
            session(LocalDate(2026, 12, 1)),
            session(today, status = SessionStatus.ENDED_EARLY),
            session(today, phase = SessionPhase.SHORT_BREAK)
        )
        assertEquals(12, daysSinceLastFocus(sessions, today, utc))
    }

    @Test
    fun oneFinishedPomodoroRestoresEverything() {
        val old = listOf(session(LocalDate(2026, 12, 1)))
        assertEquals(DecayLevel.OVERGROWN, mahallaDecay(old, today, utc))
        assertEquals(DecayLevel.NONE, mahallaDecay(old + session(today), today, utc))
    }

    @Test
    fun shieldTakesShieldedDaysOffAndSettingOffHidesDecay() {
        assertEquals(DecayLevel.NONE, decayLevelFor(3, shieldDays = 1))
        assertEquals(DecayLevel.FADED, decayLevelFor(6, shieldDays = 1))
        assertEquals(DecayLevel.NONE, decayLevelFor(3, shieldDays = 99))
        val old = listOf(session(LocalDate(2026, 12, 1)))
        assertEquals(DecayLevel.NONE, mahallaDecay(old, today, utc, enabled = false))
    }

    @Test
    fun clockSetBackNeverGoesNegative() {
        assertEquals(0, daysSinceLastFocus(listOf(session(LocalDate(2026, 12, 20))), today, utc))
    }
}
