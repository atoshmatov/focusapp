package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HabitItem(
    val id: String,
    val title: String,
    val type: HabitType = HabitType.FOCUS,
    val durationMinutes: Int = 25,
    val scheduledTime: String = "09:00", // "HH:mm" time when it alerts
    val streakDays: Int = 1,
    val isCompletedToday: Boolean = false,
    val iconType: String = "book" // "book", "code", "heart", "globe", "sparkle"
)
