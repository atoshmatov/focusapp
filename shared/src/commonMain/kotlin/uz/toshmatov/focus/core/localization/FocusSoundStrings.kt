package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import uz.toshmatov.focus.domain.model.FocusSound

/**
 * Texts of the focus background sounds (Settings card + the Android "sound is playing" notification). Kept out of
 * [FocusStrings] on purpose: that data class sits at the JVM limit of 255 constructor arguments.
 * [notificationTextTemplate] carries a `{sound}` placeholder.
 */
data class FocusSoundStrings(
    val title: String,
    val description: String,
    val off: String,
    val rain: String,
    val whiteNoise: String,
    val forest: String,
    val waves: String,
    val volume: String,
    val notificationTitle: String,
    val notificationTextTemplate: String
) {
    fun nameOf(sound: FocusSound): String = when (sound) {
        FocusSound.OFF -> off
        FocusSound.RAIN -> rain
        FocusSound.WHITE_NOISE -> whiteNoise
        FocusSound.FOREST -> forest
        FocusSound.WAVES -> waves
    }

    fun notificationText(soundName: String): String = notificationTextTemplate.replace("{sound}", soundName)

    internal fun convert(f: (String) -> String) = FocusSoundStrings(
        f(title), f(description), f(off), f(rain), f(whiteNoise), f(forest), f(waves), f(volume),
        f(notificationTitle), f(notificationTextTemplate)
    )
}

private val UzbekFocusSoundStrings = FocusSoundStrings(
    title = "Fokus tovushi",
    description = "Fokus sessiyasi davomida fonda chalinadi; pauza va tanaffusda toʻxtaydi",
    off = "Oʻchiq",
    rain = "Yomgʻir",
    whiteNoise = "Oq shovqin",
    forest = "Oʻrmon",
    waves = "Toʻlqinlar",
    volume = "Ovoz balandligi",
    notificationTitle = "Fokus tovushi chalinmoqda",
    notificationTextTemplate = "{sound} — fokus sessiyasi davomida"
)

private val RussianFocusSoundStrings = FocusSoundStrings(
    title = "Звук для фокуса",
    description = "Играет в фоне во время сессии; на паузе и в перерыве выключается",
    off = "Выкл.",
    rain = "Дождь",
    whiteNoise = "Белый шум",
    forest = "Лес",
    waves = "Волны",
    volume = "Громкость",
    notificationTitle = "Играет звук фокуса",
    notificationTextTemplate = "{sound} — во время сессии фокуса"
)

private val EnglishFocusSoundStrings = FocusSoundStrings(
    title = "Focus sound",
    description = "Plays in the background during a focus session; stops on pause and breaks",
    off = "Off",
    rain = "Rain",
    whiteNoise = "White noise",
    forest = "Forest",
    waves = "Waves",
    volume = "Volume",
    notificationTitle = "Focus sound is playing",
    notificationTextTemplate = "{sound} during your focus session"
)

fun getFocusSoundStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): FocusSoundStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekFocusSoundStrings.convert(String::toNewUzbekAlphabet) else UzbekFocusSoundStrings
        AppLanguage.RU -> RussianFocusSoundStrings
        AppLanguage.EN -> EnglishFocusSoundStrings
    }

@Composable
fun rememberFocusSoundStrings(): FocusSoundStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getFocusSoundStrings(language.language, language.uzbekNewAlphabet) }
}
