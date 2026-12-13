package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the task/habit card action buttons. Kept out of [FocusStrings] on purpose: that data class sits at
 * the JVM limit of 255 method arguments (see [HabitIconStrings]); one more field makes the class unloadable.
 */
data class CardActionStrings(
    val edit: String,
    val delete: String,
    val editHabit: String
) {
    internal fun convert(f: (String) -> String) = CardActionStrings(f(edit), f(delete), f(editHabit))
}

private val UzbekCardActionStrings = CardActionStrings("Tahrirlash", "O'chirish", "Odatni tahrirlash")
private val RussianCardActionStrings = CardActionStrings("Редактировать", "Удалить", "Изменить привычку")
private val EnglishCardActionStrings = CardActionStrings("Edit", "Delete", "Edit habit")

fun getCardActionStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): CardActionStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekCardActionStrings.convert(String::toNewUzbekAlphabet) else UzbekCardActionStrings
        AppLanguage.RU -> RussianCardActionStrings
        AppLanguage.EN -> EnglishCardActionStrings
    }

@Composable
fun rememberCardActionStrings(): CardActionStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getCardActionStrings(language.language, language.uzbekNewAlphabet) }
}
