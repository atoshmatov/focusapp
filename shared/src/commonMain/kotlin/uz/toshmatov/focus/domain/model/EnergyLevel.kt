package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class EnergyLevel(val displayName: String, val emoji: String) {
    LOW("Gentle / Low", "🌱"),
    NORMAL("Steady / Normal", "🌿"),
    HIGH("Energized / High", "⚡")
}
