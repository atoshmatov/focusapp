package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Brand copy: the tagline under the wordmark and the line on the onboarding greeting.
 * Kept out of [FocusStrings] on purpose: that data class sits at the JVM limit of 255 method arguments.
 */
data class BrandStrings(
    val tagline: String,
    val greetingBody: String
) {
    internal fun convert(f: (String) -> String) = BrandStrings(f(tagline), f(greetingBody))
}

private val UzbekBrandStrings = BrandStrings(
    tagline = "Diqqat bilan oʻsing",
    greetingBody = "Pomodoro, odatlar va vazifalar — bitta sokin ilovada."
)

private val RussianBrandStrings = BrandStrings(
    tagline = "Растите вместе с фокусом",
    greetingBody = "Помодоро, привычки и задачи — в одном спокойном приложении."
)

private val EnglishBrandStrings = BrandStrings(
    tagline = "Grow with focus",
    greetingBody = "Pomodoro, habits and tasks in one calm app."
)

fun getBrandStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): BrandStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekBrandStrings.convert(String::toNewUzbekAlphabet) else UzbekBrandStrings
        AppLanguage.RU -> RussianBrandStrings
        AppLanguage.EN -> EnglishBrandStrings
    }

@Composable
fun rememberBrandStrings(): BrandStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getBrandStrings(language.language, language.uzbekNewAlphabet) }
}
