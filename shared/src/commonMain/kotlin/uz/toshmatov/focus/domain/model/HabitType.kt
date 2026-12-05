package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class HabitType {
    FOCUS, // Requires focus timer session
    TODO   // Simple daily todo / checkmark
}
