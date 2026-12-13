package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the focus-sound mute toggle on the timer screen. Kept out of [FocusStrings] on purpose: that data class
 * sits at the JVM limit of 255 constructor arguments.
 */
data class SessionSoundStrings(
    /** Accessibility label while the sound plays (the action mutes it). */
    val mute: String,
    /** Accessibility label while muted (the action turns the sound back on). */
    val unmute: String
) {
    internal fun convert(f: (String) -> String) = SessionSoundStrings(f(mute), f(unmute))
}

private val UzbekSessionSoundStrings = SessionSoundStrings(
    mute = "Fokus tovushini oʻchirish",
    unmute = "Fokus tovushini yoqish"
)

private val RussianSessionSoundStrings = SessionSoundStrings(
    mute = "Выключить звук фокуса",
    unmute = "Включить звук фокуса"
)

private val EnglishSessionSoundStrings = SessionSoundStrings(
    mute = "Mute focus sound",
    unmute = "Unmute focus sound"
)

fun getSessionSoundStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): SessionSoundStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekSessionSoundStrings.convert(String::toNewUzbekAlphabet) else UzbekSessionSoundStrings
        AppLanguage.RU -> RussianSessionSoundStrings
        AppLanguage.EN -> EnglishSessionSoundStrings
    }

@Composable
fun rememberSessionSoundStrings(): SessionSoundStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getSessionSoundStrings(language.language, language.uzbekNewAlphabet) }
}
