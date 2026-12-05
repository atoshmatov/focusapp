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
    val note: String? = null
)
