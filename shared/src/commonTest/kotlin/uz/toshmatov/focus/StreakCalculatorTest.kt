package uz.toshmatov.focus

import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.domain.usecase.StreakCalculator
import kotlin.test.Test
import kotlin.test.assertEquals

class StreakCalculatorTest {
    private val today = LocalDate(2026, 12, 5)

    @Test
    fun countsConsecutiveDaysAndStopsAtGap() {
        val days = setOf(today, LocalDate(2026, 12, 4), LocalDate(2026, 12, 3), LocalDate(2026, 12, 1))
        assertEquals(3, StreakCalculator.currentStreak(days, today))
    }

    @Test
    fun streakSurvivesUntilTodayHasFocus() {
        val days = setOf(LocalDate(2026, 12, 4), LocalDate(2026, 12, 3))
        assertEquals(2, StreakCalculator.currentStreak(days, today))
    }

    @Test
    fun brokenStreakIsZeroAndMonthBoundaryWorks() {
        assertEquals(0, StreakCalculator.currentStreak(setOf(LocalDate(2026, 12, 2)), today))
        val across = setOf(LocalDate(2026, 12, 1), LocalDate(2026, 11, 30))
        assertEquals(2, StreakCalculator.currentStreak(across, LocalDate(2026, 12, 1)))
    }
}
