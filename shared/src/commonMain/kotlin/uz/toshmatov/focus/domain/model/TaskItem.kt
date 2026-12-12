package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val durationMinutes: Int = 25,
    val isCompleted: Boolean = false,
    val completedSessionsCount: Int = 0,
    val createdAtUtc: Long,
    val completedAtUtc: Long? = null,
    val note: String? = null,
    /** Optional reminder, "HH:mm". null = no reminder. All reminder fields default, so old saved tasks still load. */
    val reminderTime: String? = null,
    val reminderRepeat: ReminderRepeat = ReminderRepeat.ONCE,
    /** ISO weekdays 1..7, used only when [reminderRepeat] is WEEKLY. */
    val reminderDays: List<Int> = emptyList(),
    /** Exact instant of a ONCE reminder, fixed when the task is saved (so it never re-fires the next day). */
    val reminderOnceAtUtc: Long? = null,
    /** How many pomodoros the task is planned to take. 0 = not set. Defaults keep old saved tasks loadable. */
    val targetPomodoros: Int = 0,
    /** Total focus minutes spent on this task (sum of its completed pomodoro sessions). */
    val focusedMinutes: Int = 0
)
