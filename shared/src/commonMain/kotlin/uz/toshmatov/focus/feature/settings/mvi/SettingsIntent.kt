package uz.toshmatov.focus.feature.settings.mvi

import uz.toshmatov.focus.core.mvi.UiIntent

sealed interface SettingsIntent : UiIntent {
    data class ToggleSound(val enabled: Boolean) : SettingsIntent
    data class ToggleHaptics(val enabled: Boolean) : SettingsIntent
    data class SelectTheme(val darkTheme: Boolean?) : SettingsIntent
    data class SelectAccentPalette(val paletteId: String) : SettingsIntent
    data class SelectLanguage(val langCode: String) : SettingsIntent
    data class SetUzbekNewAlphabet(val enabled: Boolean) : SettingsIntent
    data class ToggleAutoBreaks(val enabled: Boolean) : SettingsIntent
    data class SetDailyGoal(val minutes: Int) : SettingsIntent
    data class SetBreakDuration(val minutes: Int) : SettingsIntent
    data class ToggleKeepScreenAwake(val enabled: Boolean) : SettingsIntent
    data class SetSoundChime(val chime: String) : SettingsIntent
    data object ReplayOnboarding : SettingsIntent
    data class ToggleDailyReminder(val enabled: Boolean) : SettingsIntent
    data class SetDailyReminderTime(val time: String) : SettingsIntent
    data class ToggleMahallaDecay(val enabled: Boolean) : SettingsIntent
    data object RequestClearAllData : SettingsIntent
    data object ConfirmClearAllData : SettingsIntent
    data object DismissClearDataDialog : SettingsIntent
}
