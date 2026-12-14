package uz.toshmatov.focus.core.localization

import uz.toshmatov.focus.domain.model.FocusPreset

/** Preset name in the user's language; [FocusPreset.displayName] is an English fallback only. */
fun FocusPreset.localizedName(strings: FocusStrings): String = when (this) {
    FocusPreset.QUICK_FOCUS -> strings.quickFocus
    FocusPreset.CLASSIC_POMODORO -> strings.pomodoro
    FocusPreset.DEEP_WORK -> strings.deepWork
    FocusPreset.LONG_FOCUS -> strings.longFocus
    FocusPreset.CUSTOM -> strings.customDuration
}
