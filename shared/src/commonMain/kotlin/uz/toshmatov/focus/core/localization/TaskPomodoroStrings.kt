package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the task reminder + pomodoro link. Kept out of [FocusStrings] on purpose: that data class sits at the
 * JVM limit of 255 method arguments (see [HabitIconStrings]); one more field makes the class unloadable.
 */
data class TaskPomodoroStrings(
    val reminderHint: String,
    val reminderNone: String,
    val reminderPickTime: String,
    val reminderRemove: String,
    val pomodoroNeededTitle: String,
    val pomodoroNeededHint: String,
    val pomodoroNotSet: String,
    val pomodoroUnit: String,
    val startPomodoro: String,
    val focusedTotalFormat: String
) {
    internal fun convert(f: (String) -> String) = TaskPomodoroStrings(
        f(reminderHint), f(reminderNone), f(reminderPickTime), f(reminderRemove), f(pomodoroNeededTitle),
        f(pomodoroNeededHint), f(pomodoroNotSet), f(pomodoroUnit), f(startPomodoro), f(focusedTotalFormat)
    )
}

private val UzbekTaskPomodoroStrings = TaskPomodoroStrings(
    reminderHint = "Shu vaqtda eslatamiz",
    reminderNone = "Vaqt tanlamasangiz, eslatma kelmaydi",
    reminderPickTime = "Eslatma vaqtini tanlash",
    reminderRemove = "Eslatmani olib tashlash",
    pomodoroNeededTitle = "Necha pomodoro kerak",
    pomodoroNeededHint = "1 pomodoro = 25 daqiqa fokus. Ixtiyoriy.",
    pomodoroNotSet = "Belgilanmagan",
    pomodoroUnit = "pomodoro",
    startPomodoro = "Pomodoro boshlash",
    focusedTotalFormat = "%d daq fokus"
)

private val RussianTaskPomodoroStrings = TaskPomodoroStrings(
    reminderHint = "Напомним в это время",
    reminderNone = "Если не выбрать время, напоминания не будет",
    reminderPickTime = "Выбрать время напоминания",
    reminderRemove = "Убрать напоминание",
    pomodoroNeededTitle = "Сколько помодоро нужно",
    pomodoroNeededHint = "1 помодоро = 25 минут фокуса. Необязательно.",
    pomodoroNotSet = "Не задано",
    pomodoroUnit = "помодоро",
    startPomodoro = "Начать помодоро",
    focusedTotalFormat = "%d мин фокуса"
)

private val EnglishTaskPomodoroStrings = TaskPomodoroStrings(
    reminderHint = "We will remind you at this time",
    reminderNone = "No time picked, no reminder",
    reminderPickTime = "Pick a reminder time",
    reminderRemove = "Remove reminder",
    pomodoroNeededTitle = "How many pomodoros needed",
    pomodoroNeededHint = "1 pomodoro = 25 minutes of focus. Optional.",
    pomodoroNotSet = "Not set",
    pomodoroUnit = "pomodoro",
    startPomodoro = "Start pomodoro",
    focusedTotalFormat = "%d min focused"
)

fun getTaskPomodoroStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): TaskPomodoroStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekTaskPomodoroStrings.convert(String::toNewUzbekAlphabet) else UzbekTaskPomodoroStrings
        AppLanguage.RU -> RussianTaskPomodoroStrings
        AppLanguage.EN -> EnglishTaskPomodoroStrings
    }

@Composable
fun rememberTaskPomodoroStrings(): TaskPomodoroStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getTaskPomodoroStrings(language.language, language.uzbekNewAlphabet) }
}

/** "2 / 3 pomodoro" when a target is set, "2 pomodoro" otherwise, null when there is nothing to show. */
fun pomodoroProgressText(done: Int, target: Int, unit: String): String? = when {
    target > 0 -> "$done / $target $unit"
    done > 0 -> "$done $unit"
    else -> null
}
