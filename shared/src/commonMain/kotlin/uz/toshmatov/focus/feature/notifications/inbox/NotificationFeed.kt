package uz.toshmatov.focus.feature.notifications.inbox

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import uz.toshmatov.focus.core.localization.NotificationUiStrings
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.HabitType
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.reminder.parseTime
import kotlin.time.Instant

/** What produced an inbox entry; drives its icon and tonal colour. */
enum class InboxKind { TASK_REMINDER, HABIT_REMINDER, SESSION_DONE, ACHIEVEMENT, SYSTEM }

enum class InboxGroup { TODAY, YESTERDAY, EARLIER }

data class InboxNotification(
    /** Stable per occurrence, e.g. "habit:{id}:{date}"; used for read / dismissed state. */
    val id: String,
    val kind: InboxKind,
    val title: String,
    val body: String,
    val atUtc: Long,
    val isRead: Boolean,
    /** Habit icon id (habit reminders / streaks), resolved with HabitIcons in the UI. */
    val iconId: String? = null,
)

/** Read / dismissed bookkeeping, persisted by [NotificationInboxStore]. */
data class InboxState(
    val readBeforeUtc: Long = 0L,
    val readIds: Set<String> = emptySet(),
    val dismissedIds: Set<String> = emptySet(),
    /** In-memory "send test" entries (atUtc list); not persisted. */
    val testAtUtc: List<Long> = emptyList(),
)

/**
 * The app keeps no log of delivered notifications, so the inbox is *derived* from data we already own:
 * reminders whose time has passed (habits / tasks), completed focus sessions and streak milestones,
 * over the last [WINDOW_DAYS] days. Pure: easy to test, no platform calls.
 */
object NotificationFeed {
    const val WINDOW_DAYS = 7
    private val STREAK_MILESTONES = setOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)

    fun build(
        habits: List<HabitItem>,
        completions: List<HabitCompletion>,
        tasks: List<TaskItem>,
        sessions: List<FocusSession>,
        state: InboxState,
        strings: NotificationUiStrings,
        nowUtc: Long,
        zone: TimeZone = TimeZone.currentSystemDefault(),
    ): List<InboxNotification> {
        val today = Instant.fromEpochMilliseconds(nowUtc).toLocalDateTime(zone).date
        val windowStart = today.minus(DatePeriod(days = WINDOW_DAYS - 1)).atMillis(0, 0, zone)
        val out = ArrayList<InboxNotification>()
        val doneOn = completions.groupBy { it.habitId }.mapValues { (_, list) -> list.map { it.date }.toSet() }

        fun add(id: String, kind: InboxKind, title: String, body: String, at: Long, iconId: String? = null) {
            if (at > nowUtc || at < windowStart || id in state.dismissedIds) return
            out += InboxNotification(
                id, kind, title, body, at,
                isRead = at <= state.readBeforeUtc || id in state.readIds,
                iconId = iconId
            )
        }

        // Habit reminders: today, plus yesterday when the habit already existed (it has an older completion).
        habits.forEach { habit ->
            val (h, m) = parseTime(habit.scheduledTime) ?: return@forEach
            val habitDays = doneOn[habit.id].orEmpty()
            val yesterday = today.minus(DatePeriod(days = 1))
            val existedYesterday = habitDays.any { it <= yesterday.toString() }
            listOfNotNull(today, yesterday.takeIf { existedYesterday }).forEach { day ->
                val done = day.toString() in habitDays
                val body = when {
                    done -> strings.habitDoneBody
                    habit.type == HabitType.FOCUS -> strings.habitFocus(habit.durationMinutes)
                    else -> strings.habitTodoBody
                }
                add("habit:${habit.id}:$day", InboxKind.HABIT_REMINDER, habit.title, body, day.atMillis(h, m, zone), habit.iconType)
            }
            // Streak milestone, stamped at the habit's reminder time (or now, if it was done early).
            if (habit.isCompletedToday && habit.streakDays in STREAK_MILESTONES) {
                add(
                    "streak:${habit.id}:${habit.streakDays}",
                    InboxKind.ACHIEVEMENT,
                    strings.streak(habit.streakDays),
                    strings.streakText(habit.title, habit.streakDays),
                    minOf(nowUtc, today.atMillis(h, m, zone))
                )
            }
        }

        // Task reminders that already fired.
        tasks.filter { it.reminderTime != null }.forEach { task ->
            val body = if (task.durationMinutes > 0) strings.taskBody(task.durationMinutes) else strings.taskReminderBodyNoTime
            taskOccurrences(task, today, zone).forEach { at ->
                if (at >= task.createdAtUtc) add("task:${task.id}:$at", InboxKind.TASK_REMINDER, task.title, body, at)
            }
        }

        // Finished focus sessions.
        sessions.asSequence()
            .filter { it.status == SessionStatus.COMPLETED && it.phase == SessionPhase.FOCUS }
            .forEach { s ->
                val at = s.endedAtUtc ?: s.expectedEndAtUtc
                val minutes = (s.plannedDurationMs / 60_000L).toInt()
                val title = s.taskTitleSnapshot?.takeIf { it.isNotBlank() } ?: strings.freeFocus
                add("session:${s.id}", InboxKind.SESSION_DONE, strings.sessionDoneTitle, strings.sessionBody(title, minutes), at)
            }

        state.testAtUtc.forEach { at ->
            add("system:test:$at", InboxKind.SYSTEM, strings.testTitle, strings.testBody, at)
        }

        return out.sortedByDescending { it.atUtc }
    }

    fun groupOf(atUtc: Long, nowUtc: Long, zone: TimeZone = TimeZone.currentSystemDefault()): InboxGroup {
        val today = Instant.fromEpochMilliseconds(nowUtc).toLocalDateTime(zone).date
        val day = Instant.fromEpochMilliseconds(atUtc).toLocalDateTime(zone).date
        return when (day) {
            today -> InboxGroup.TODAY
            today.minus(DatePeriod(days = 1)) -> InboxGroup.YESTERDAY
            else -> InboxGroup.EARLIER
        }
    }

    private fun taskOccurrences(task: TaskItem, today: LocalDate, zone: TimeZone): List<Long> {
        if (task.reminderRepeat == ReminderRepeat.ONCE) return listOfNotNull(task.reminderOnceAtUtc)
        if (task.isCompleted) return emptyList()
        val (h, m) = parseTime(task.reminderTime.orEmpty()) ?: return emptyList()
        val allowed = if (task.reminderRepeat == ReminderRepeat.WEEKLY) task.reminderDays.toSet() else (1..7).toSet()
        return (0 until WINDOW_DAYS).mapNotNull { back ->
            val day = today.minus(DatePeriod(days = back))
            if (day.dayOfWeek.ordinal + 1 in allowed) day.atMillis(h, m, zone) else null
        }
    }

    private fun LocalDate.atMillis(h: Int, m: Int, zone: TimeZone): Long =
        LocalDateTime(year, month.ordinal + 1, day, h, m).toInstant(zone).toEpochMilliseconds()
}
