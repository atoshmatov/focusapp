package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the delete-confirmation dialogs (task / habit). Kept out of [FocusStrings] on purpose: that data class
 * sits at the JVM limit of 255 method arguments (see [HabitIconStrings]).
 *
 * The message templates carry a `%s` placeholder for the item name, see [taskMessage] / [habitMessage].
 */
data class DeleteConfirmStrings(
    val taskTitle: String,
    val taskMessageFormat: String,
    val habitTitle: String,
    val habitMessageFormat: String,
    val cancel: String,
    val delete: String
) {
    fun taskMessage(name: String): String = taskMessageFormat.replace("%s", name)
    fun habitMessage(name: String): String = habitMessageFormat.replace("%s", name)

    internal fun convert(f: (String) -> String) = DeleteConfirmStrings(
        f(taskTitle), f(taskMessageFormat), f(habitTitle), f(habitMessageFormat), f(cancel), f(delete)
    )
}

private val UzbekDeleteConfirmStrings = DeleteConfirmStrings(
    taskTitle = "Vazifani oʻchirasizmi?",
    taskMessageFormat = "«%s» butunlay oʻchiriladi. Buni qaytarib boʻlmaydi.",
    habitTitle = "Odatni oʻchirasizmi?",
    habitMessageFormat = "«%s» va uning streak tarixi oʻchiriladi. Buni qaytarib boʻlmaydi.",
    cancel = "Bekor qilish",
    delete = "Oʻchirish"
)

private val RussianDeleteConfirmStrings = DeleteConfirmStrings(
    taskTitle = "Удалить задачу?",
    taskMessageFormat = "«%s» будет удалена навсегда. Это действие нельзя отменить.",
    habitTitle = "Удалить привычку?",
    habitMessageFormat = "«%s» и история её серии будут удалены. Это действие нельзя отменить.",
    cancel = "Отмена",
    delete = "Удалить"
)

private val EnglishDeleteConfirmStrings = DeleteConfirmStrings(
    taskTitle = "Delete this task?",
    taskMessageFormat = "“%s” will be deleted permanently. This cannot be undone.",
    habitTitle = "Delete this habit?",
    habitMessageFormat = "“%s” and its streak history will be deleted. This cannot be undone.",
    cancel = "Cancel",
    delete = "Delete"
)

fun getDeleteConfirmStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): DeleteConfirmStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekDeleteConfirmStrings.convert(String::toNewUzbekAlphabet) else UzbekDeleteConfirmStrings
        AppLanguage.RU -> RussianDeleteConfirmStrings
        AppLanguage.EN -> EnglishDeleteConfirmStrings
    }

@Composable
fun rememberDeleteConfirmStrings(): DeleteConfirmStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getDeleteConfirmStrings(language.language, language.uzbekNewAlphabet) }
}
