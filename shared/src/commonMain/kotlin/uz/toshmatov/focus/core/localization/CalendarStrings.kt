package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the stats calendar / heat map. Kept out of [FocusStrings] on purpose: that data class sits at the
 * JVM limit of 255 method arguments (see [HabitIconStrings]).
 *
 * [monthNames] are nominative ("Dekabr 2026"), [monthNamesOf] are used after a day number ("13 dekabr").
 */
data class CalendarStrings(
    val title: String,
    val previousMonth: String,
    val nextMonth: String,
    val monthNames: List<String>,
    val monthNamesOf: List<String>,
    val less: String,
    val more: String,
    val weekSummary: String,
    val monthSummary: String,
    val totalFocus: String,
    val bestStreak: String,
    val averagePerDay: String,
    val daysShort: String,
    val habitsDone: String,
    val focusTime: String,
    val pomodoros: String,
    val noHabitsDone: String,
    val noActivity: String,
    val close: String
) {
    fun monthTitle(year: Int, month: Int): String = "${monthNames[month - 1]} $year"
    fun dayTitle(year: Int, month: Int, day: Int): String = "$day ${monthNamesOf[month - 1]} $year"

    internal fun convert(f: (String) -> String) = CalendarStrings(
        f(title), f(previousMonth), f(nextMonth), monthNames.map(f), monthNamesOf.map(f), f(less), f(more),
        f(weekSummary), f(monthSummary), f(totalFocus), f(bestStreak), f(averagePerDay), f(daysShort),
        f(habitsDone), f(focusTime), f(pomodoros), f(noHabitsDone), f(noActivity), f(close)
    )
}

private val UzbekCalendarStrings = CalendarStrings(
    title = "Odatlar kalendari",
    previousMonth = "Oldingi oy",
    nextMonth = "Keyingi oy",
    monthNames = listOf("Yanvar", "Fevral", "Mart", "Aprel", "May", "Iyun", "Iyul", "Avgust", "Sentabr", "Oktabr", "Noyabr", "Dekabr"),
    monthNamesOf = listOf("yanvar", "fevral", "mart", "aprel", "may", "iyun", "iyul", "avgust", "sentabr", "oktabr", "noyabr", "dekabr"),
    less = "Kam",
    more = "Koʻp",
    weekSummary = "Oxirgi 7 kun",
    monthSummary = "Shu oy",
    totalFocus = "Jami fokus",
    bestStreak = "Eng yaxshi streak",
    averagePerDay = "Kuniga oʻrtacha",
    daysShort = "kun",
    habitsDone = "Bajarilgan odatlar",
    focusTime = "Fokus vaqti",
    pomodoros = "Pomodoro",
    noHabitsDone = "Bu kuni odat bajarilmagan",
    noActivity = "Bu kunda faollik yoʻq",
    close = "Yopish"
)

private val RussianCalendarStrings = CalendarStrings(
    title = "Календарь привычек",
    previousMonth = "Предыдущий месяц",
    nextMonth = "Следующий месяц",
    monthNames = listOf("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"),
    monthNamesOf = listOf("января", "февраля", "марта", "апреля", "мая", "июня", "июля", "августа", "сентября", "октября", "ноября", "декабря"),
    less = "Меньше",
    more = "Больше",
    weekSummary = "Последние 7 дней",
    monthSummary = "Этот месяц",
    totalFocus = "Всего фокуса",
    bestStreak = "Лучшая серия",
    averagePerDay = "В среднем в день",
    daysShort = "дн",
    habitsDone = "Выполненные привычки",
    focusTime = "Время фокуса",
    pomodoros = "Помодоро",
    noHabitsDone = "В этот день привычки не выполнены",
    noActivity = "В этот день активности нет",
    close = "Закрыть"
)

private val EnglishCalendarStrings = CalendarStrings(
    title = "Habit calendar",
    previousMonth = "Previous month",
    nextMonth = "Next month",
    monthNames = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    monthNamesOf = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    less = "Less",
    more = "More",
    weekSummary = "Last 7 days",
    monthSummary = "This month",
    totalFocus = "Total focus",
    bestStreak = "Best streak",
    averagePerDay = "Daily average",
    daysShort = "d",
    habitsDone = "Habits done",
    focusTime = "Focus time",
    pomodoros = "Pomodoros",
    noHabitsDone = "No habits done this day",
    noActivity = "No activity this day",
    close = "Close"
)

fun getCalendarStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): CalendarStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekCalendarStrings.convert(String::toNewUzbekAlphabet) else UzbekCalendarStrings
        AppLanguage.RU -> RussianCalendarStrings
        AppLanguage.EN -> EnglishCalendarStrings
    }

@Composable
fun rememberCalendarStrings(): CalendarStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getCalendarStrings(language.language, language.uzbekNewAlphabet) }
}
