package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class UserPreferences(
    val defaultPreset: FocusPreset = FocusPreset.CLASSIC_POMODORO,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val darkTheme: Boolean? = null, // null = system default, true = dark, false = light
    /** Accent colour palette id (see AccentPalette): "calm", "sage", "ocean", "sunset", "lavender". */
    val accentPalette: String = "calm",
    val languageCode: String = "uz", // "uz", "ru", "en"
    val uzbekNewAlphabet: Boolean = false, // improved Uzbek alphabet (only applies when languageCode == "uz")
    val isOnboardingCompleted: Boolean = false,
    val recoveryPromptEnabled: Boolean = true,
    val autoStartBreaks: Boolean = false,
    val dailyGoalMinutes: Int = 120, // 2 hours default
    val breakDurationMinutes: Int = 5,
    val keepScreenAwake: Boolean = true,
    val soundChime: String = "bell", // "bell", "forest", "drop", "silent"
    /** Background sound looped during a focus session: a [FocusSound.id], "off" = none. */
    val focusSound: String = FocusSound.OFF.id,
    /** Volume of the background sound, 0..1. */
    val focusSoundVolume: Float = 0.6f,
    /** Smart daily nudge (at most one a day). Needs [notificationsEnabled] and the OS permission too. */
    val dailyReminderEnabled: Boolean = true,
    val dailyReminderTime: String = "19:00", // "HH:mm"
    /** Off = the mahalla never looks run-down, whatever the break in focusing. */
    val mahallaDecayEnabled: Boolean = true,
    /** ISO date (local) the app was last opened; drives the "no response" back-off of the daily nudge. */
    val lastAppOpenDate: String? = null,
    /** Streak shields in the bank (cached from the focus history; see StreakShield). */
    val shieldCount: Int = 0,
    /** ISO dates a shield forgave. */
    val shieldSpentDays: List<String> = emptyList(),
    /** Latest forgiven day the "shield saved you" note was shown for. */
    val shieldNoticeSeenThrough: String? = null,
    /** ISO date the daily-goal confetti was last shown. */
    val goalCelebratedDate: String? = null,
    /** "days@date" of the last streak milestone celebrated. */
    val milestoneCelebrated: String? = null
)
