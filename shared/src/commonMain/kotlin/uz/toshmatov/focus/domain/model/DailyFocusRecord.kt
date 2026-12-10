package uz.toshmatov.focus.domain.model

import kotlinx.datetime.DayOfWeek
import kotlinx.serialization.Serializable

@Serializable
data class DailyFocusRecord(
    val dateIso: String, // e.g. "2026-11-29"
    val dayOfWeek: DayOfWeek, // localized to a label in the UI layer
    val totalFocusMinutes: Int,
    val completedSessionsCount: Int
)
