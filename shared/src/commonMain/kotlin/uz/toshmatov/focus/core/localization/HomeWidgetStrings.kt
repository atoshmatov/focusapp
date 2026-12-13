package uz.toshmatov.focus.core.localization

/**
 * Texts of the home-screen widget (Android Glance / iOS WidgetKit). Kept out of [FocusStrings] on purpose: that
 * data class sits at the JVM limit of 255 constructor arguments. [streakTemplate] carries an `{n}` placeholder.
 */
data class HomeWidgetStrings(
    val title: String,
    val streakTemplate: String,
    val noHabits: String,
    /** Congratulation shown when every habit of the day is done. */
    val allDone: String = ""
) {
    fun streakDays(n: Int): String = streakTemplate.replace("{n}", n.toString())
}

private val UzbekHomeWidgetStrings = HomeWidgetStrings(
    title = "Bugungi odatlar",
    streakTemplate = "{n} kunlik streak",
    noHabits = "Hali odat yoʻq — ilovada qoʻshing",
    allDone = "Barakalla! Bugun hammasi bajarildi"
)

private val RussianHomeWidgetStrings = HomeWidgetStrings(
    title = "Привычки на сегодня",
    streakTemplate = "Серия: {n} дн.",
    noHabits = "Привычек пока нет — добавьте в приложении",
    allDone = "Отлично! Все привычки выполнены"
)

private val EnglishHomeWidgetStrings = HomeWidgetStrings(
    title = "Today's habits",
    streakTemplate = "{n}-day streak",
    noHabits = "No habits yet — add one in the app",
    allDone = "Well done! Everything is done today"
)

fun getHomeWidgetStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): HomeWidgetStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) {
            UzbekHomeWidgetStrings.run {
                HomeWidgetStrings(
                    title.toNewUzbekAlphabet(), streakTemplate.toNewUzbekAlphabet(), noHabits.toNewUzbekAlphabet(),
                    allDone.toNewUzbekAlphabet()
                )
            }
        } else UzbekHomeWidgetStrings
        AppLanguage.RU -> RussianHomeWidgetStrings
        AppLanguage.EN -> EnglishHomeWidgetStrings
    }
