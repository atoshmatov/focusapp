package uz.toshmatov.focus.feature.notifications

data class ScheduledReminderItem(
    val id: String,
    val title: String,
    val time: String,
    val subtitle: String,
    val isHabit: Boolean,
    val isEnabled: Boolean = true
)
