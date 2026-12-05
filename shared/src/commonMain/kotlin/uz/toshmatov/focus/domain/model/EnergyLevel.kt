package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class EnergyLevel(val displayName: String, val emoji: String) {
    LOW("Gentle / Low", "🌱"),
    NORMAL("Steady / Normal", "🌿"),
    HIGH("Energized / High", "⚡");

    val suggestedPreset: FocusPreset
        get() = when (this) {
            LOW -> FocusPreset.QUICK_FOCUS
            NORMAL -> FocusPreset.CLASSIC_POMODORO
            HIGH -> FocusPreset.DEEP_WORK
        }
}
