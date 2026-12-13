package uz.toshmatov.focus.core.localization

enum class AppLanguage(val title: String, val code: String) {
    UZ("Oʻzbekcha", "uz"),
    RU("Русский", "ru"),
    EN("English", "en")
}

/**
 * The active UI language, for the small string bundles kept outside [FocusStrings]
 * (that class is at the 255-argument JVM limit). Provided once in the nav host.
 */
data class LanguageSelection(
    val language: AppLanguage = AppLanguage.UZ,
    val uzbekNewAlphabet: Boolean = false
)

val LocalLanguageSelection = androidx.compose.runtime.staticCompositionLocalOf { LanguageSelection() }
