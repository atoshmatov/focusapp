package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class FocusPreset(val defaultMinutes: Int, val displayName: String) {
    QUICK_FOCUS(15, "Quick Focus"),
    CLASSIC_POMODORO(25, "Pomodoro"),
    DEEP_WORK(45, "Deep Work"),
    LONG_FOCUS(60, "Long Focus"),
    CUSTOM(30, "Custom")
}
