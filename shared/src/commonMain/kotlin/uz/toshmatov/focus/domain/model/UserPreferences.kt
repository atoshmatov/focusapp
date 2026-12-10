package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class UserPreferences(
    val defaultPreset: FocusPreset = FocusPreset.CLASSIC_POMODORO,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val darkTheme: Boolean? = null, // null = system default, true = dark, false = light
    val languageCode: String = "uz", // "uz", "ru", "en"
    val uzbekNewAlphabet: Boolean = false, // improved Uzbek alphabet (only applies when languageCode == "uz")
    val isOnboardingCompleted: Boolean = false,
    val recoveryPromptEnabled: Boolean = true,
    val autoStartBreaks: Boolean = false,
    val dailyGoalMinutes: Int = 120, // 2 hours default
    val breakDurationMinutes: Int = 5,
    val keepScreenAwake: Boolean = true,
    val soundChime: String = "bell" // "bell", "forest", "drop", "silent"
)
