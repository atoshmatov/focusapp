package uz.toshmatov.focus.domain.usecase

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/**
 * Counts consecutive local days with at least 1 minute of focus.
 * If [today] has no focus yet, the streak still counts up to yesterday (no guilt before the day ends).
 */
object StreakCalculator {
    fun currentStreak(focusDays: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in focusDays) today else today.minus(DatePeriod(days = 1))
        var streak = 0
        while (day in focusDays) {
            streak++
            day = day.minus(DatePeriod(days = 1))
        }
        return streak
    }
}
