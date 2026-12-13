package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ReminderRepeat {
    /** Fires once, at the next occurrence of the chosen time. */
    ONCE,
    DAILY,
    /** Fires on the chosen ISO weekdays (1 = Monday ... 7 = Sunday). */
    WEEKLY
}
