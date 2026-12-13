package uz.toshmatov.focus.core.localization

/**
 * Texts of the home-screen widget (Android Glance / iOS WidgetKit). Kept out of [FocusStrings] on purpose: that
 * data class sits at the JVM limit of 255 constructor arguments. [streakTemplate] carries an `{n}` placeholder.
 */
data class HomeWidgetStrings(
    val title: String,
    val streakTemplate: String,
    val noHabits: String
) {
    fun streakDays(n: Int): String = streakTemplate.replace("{n}", n.toString())
}

private val UzbekHomeWidgetStrings = HomeWidgetStrings(
    title = "Bugungi odatlar",
    streakTemplate = "{n} kunlik streak",
    noHabits = "Bugun uchun odat yoʻq"
)

private val RussianHomeWidgetStrings = HomeWidgetStrings(
    title = "Привычки на сегодня",
    streakTemplate = "Серия: {n} дн.",
    noHabits = "Нет привычек на сегодня"
)

private val EnglishHomeWidgetStrings = HomeWidgetStrings(
    title = "Today's habits",
    streakTemplate = "{n}-day streak",
    noHabits = "No habits for today"
)

fun getHomeWidgetStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): HomeWidgetStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) {
            UzbekHomeWidgetStrings.run {
                HomeWidgetStrings(
                    title.toNewUzbekAlphabet(), streakTemplate.toNewUzbekAlphabet(), noHabits.toNewUzbekAlphabet()
                )
            }
        } else UzbekHomeWidgetStrings
        AppLanguage.RU -> RussianHomeWidgetStrings
        AppLanguage.EN -> EnglishHomeWidgetStrings
    }
