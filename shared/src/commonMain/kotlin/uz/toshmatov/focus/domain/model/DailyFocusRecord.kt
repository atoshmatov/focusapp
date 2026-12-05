package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DailyFocusRecord(
    val dateIso: String, // e.g. "2026-11-29"
    val dayName: String, // e.g. "Sun"
    val totalFocusMinutes: Int,
    val completedSessionsCount: Int
)
