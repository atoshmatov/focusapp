package uz.toshmatov.focus.domain.model

import kotlinx.datetime.LocalDate

/** One calendar cell: what was done on [date] (local day). */
data class CalendarDay(
    val date: LocalDate,
    val completedHabitTitles: List<String>,
    val focusMinutes: Int,
    val pomodoroCount: Int,
    /** 0f..1f share of the user's habits done that day; drives the heat-map colour. */
    val intensity: Float,
    val isToday: Boolean,
    val isFuture: Boolean
) {
    val isEmpty: Boolean get() = completedHabitTitles.isEmpty() && focusMinutes == 0 && pomodoroCount == 0
}

/** Totals over a period (last 7 days, or one month). */
data class PeriodSummary(
    val totalFocusMinutes: Int = 0,
    /** Longest run of consecutive active days (focus or any habit done) inside the period. */
    val bestStreakDays: Int = 0,
    /** Focus minutes per elapsed day of the period (future days are not counted). */
    val averageFocusMinutesPerDay: Int = 0
)

data class MonthCalendar(
    val year: Int = 1970,
    /** 1..12 */
    val month: Int = 1,
    /** Empty cells before day 1 so the grid starts on Monday (0..6). */
    val leadingBlankDays: Int = 0,
    val days: List<CalendarDay> = emptyList(),
    val isCurrentMonth: Boolean = true,
    val monthSummary: PeriodSummary = PeriodSummary(),
    val weekSummary: PeriodSummary = PeriodSummary()
)
