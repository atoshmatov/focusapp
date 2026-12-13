package uz.toshmatov.focus.domain.reminder

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import uz.toshmatov.focus.feature.mahalla.DecayLevel
import uz.toshmatov.focus.feature.mahalla.decayLevelFor

/** What the daily nudge says (the planner picks one per day, most urgent first). */
sealed interface SmartReminderMessage {
    /** The habit streak ends today unless a habit gets done. */
    data class StreakAtRisk(val streakDays: Int) : SmartReminderMessage
    /** The mahalla is run-down: one pomodoro revives it. */
    data object MahallaMissesYou : SmartReminderMessage
    data class HabitsPending(val count: Int) : SmartReminderMessage
}

data class SmartReminderDay(val date: LocalDate, val message: SmartReminderMessage)

/** Everything the planner knows, as plain values (no clock, no storage) so it is trivially testable. */
data class SmartReminderInput(
    val today: LocalDate,
    /** Minutes since local midnight, now. */
    val nowMinuteOfDay: Int,
    /** "HH:mm" chosen in Settings. */
    val time: String,
    /** Last day the app was opened; null = unknown, counted as today. */
    val lastOpenDate: LocalDate?,
    val focusedToday: Boolean,
    val totalHabits: Int,
    val habitsPendingToday: Int,
    /** Habit streak (days) that ends today if no habit is done. 0 when today already has a habit or no streak. */
    val streakAtRiskDays: Int,
    /** Null = never focused. */
    val daysSinceLastFocus: Int?,
    val decayEnabled: Boolean
)

const val SMART_REMINDER_QUIET_AFTER_DAYS = 3
const val SMART_REMINDER_STOP_AFTER_DAYS = 14
private const val WEEK = 7

/**
 * The next nudges, at most one per day, none for today if it was already missed or focus is done.
 * Back-off by days since the app was last opened (gap): 0..2 daily; from 3 days once a week (3, 10); after 14 none.
 * Re-run on every app open / finished focus, so opening the app starts the cycle over.
 */
fun planSmartReminders(input: SmartReminderInput): List<SmartReminderDay> {
    val (h, m) = parseTime(input.time) ?: return emptyList()
    val out = ArrayList<SmartReminderDay>()
    val lastOpen = input.lastOpenDate?.takeIf { it <= input.today } ?: input.today
    for (offset in 0..SMART_REMINDER_STOP_AFTER_DAYS) {
        val date = input.today.plus(DatePeriod(days = offset))
        val gap = lastOpen.daysUntil(date)
        if (gap > SMART_REMINDER_STOP_AFTER_DAYS) break
        if (gap >= SMART_REMINDER_QUIET_AFTER_DAYS && (gap - SMART_REMINDER_QUIET_AFTER_DAYS) % WEEK != 0) continue
        if (offset == 0 && (input.focusedToday || h * 60 + m <= input.nowMinuteOfDay)) continue

        val message = messageFor(input, offset) ?: continue
        out += SmartReminderDay(date, message)
    }
    return out
}

private fun messageFor(input: SmartReminderInput, offset: Int): SmartReminderMessage? {
    // Only today is known for sure: a streak or a habit count says nothing about days that have not happened.
    if (offset == 0 && input.streakAtRiskDays > 0) return SmartReminderMessage.StreakAtRisk(input.streakAtRiskDays)
    val runDown = input.decayEnabled && decayLevelFor(input.daysSinceLastFocus?.plus(offset)) != DecayLevel.NONE
    if (runDown) return SmartReminderMessage.MahallaMissesYou
    val pending = if (offset == 0) input.habitsPendingToday else input.totalHabits
    return if (pending > 0) SmartReminderMessage.HabitsPending(pending) else null
}
