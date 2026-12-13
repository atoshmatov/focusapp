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
    val allDone: String = "",
    /** Small caption under the big counter in the ring ("today"). */
    val today: String = "",
    /** Progress line with `{done}` / `{total}` placeholders. */
    val progressTemplate: String = "",
    /** Call to action on the empty widget. */
    val addHabit: String = "",
    /** Texts of the Focus / Mahalla / Streak widgets. */
    val extra: WidgetExtraStrings = WidgetExtraStrings()
) {
    fun streakDays(n: Int): String = streakTemplate.replace("{n}", n.toString())
}

/**
 * Texts of the focus, mahalla and streak widgets (`{n}` placeholders). Shipped inside the snapshot, so the widget
 * code of both platforms only draws them.
 */
@kotlinx.serialization.Serializable
data class WidgetExtraStrings(
    val focusTitle: String = "",
    val focusCta: String = "",
    val minutesShort: String = "",
    val goalTemplate: String = "",
    val mahallaTitle: String = "",
    val buildingsTemplate: String = "",
    val mahallaFresh: String = "",
    val mahallaEmpty: String = "",
    val mahallaFadedTitle: String = "",
    val mahallaFadedBody: String = "",
    val streakTitle: String = "",
    val daysUnit: String = "",
    val shieldsTemplate: String = "",
    val weekTitle: String = "",
    val streakEmpty: String = ""
) {
    fun map(f: (String) -> String) = WidgetExtraStrings(
        f(focusTitle), f(focusCta), f(minutesShort), f(goalTemplate), f(mahallaTitle), f(buildingsTemplate),
        f(mahallaFresh), f(mahallaEmpty), f(mahallaFadedTitle), f(mahallaFadedBody), f(streakTitle), f(daysUnit),
        f(shieldsTemplate), f(weekTitle), f(streakEmpty)
    )
}

private val UzbekHomeWidgetStrings = HomeWidgetStrings(
    title = "Bugungi odatlar",
    streakTemplate = "{n} kunlik streak",
    noHabits = "Hali odat yoʻq — ilovada qoʻshing",
    allDone = "Barakalla! Bugun hammasi bajarildi",
    today = "bugun",
    progressTemplate = "{done} / {total} bajarildi",
    addHabit = "Odat qoʻshish",
    extra = WidgetExtraStrings(
        focusTitle = "Fokus",
        focusCta = "Boshlash",
        minutesShort = "daq",
        goalTemplate = "Maqsad: {n} daq",
        mahallaTitle = "Mening mahallam",
        buildingsTemplate = "{n} ta bino",
        mahallaFresh = "Mahalla gullab-yashnamoqda",
        mahallaEmpty = "Birinchi pomodoro — birinchi bino",
        mahallaFadedTitle = "Sizni sogʻindik",
        mahallaFadedBody = "Bitta pomodoro, mahalla yana jonlanadi",
        streakTitle = "Streak",
        daysUnit = "kun",
        shieldsTemplate = "{n} qalqon",
        weekTitle = "Bu hafta",
        streakEmpty = "Bugun boshlang — streak shu yerdan"
    )
)

private val RussianHomeWidgetStrings = HomeWidgetStrings(
    title = "Привычки на сегодня",
    streakTemplate = "Серия: {n} дн.",
    noHabits = "Привычек пока нет — добавьте в приложении",
    allDone = "Отлично! Все привычки выполнены",
    today = "сегодня",
    progressTemplate = "Выполнено {done} из {total}",
    addHabit = "Добавить привычку",
    extra = WidgetExtraStrings(
        focusTitle = "Фокус",
        focusCta = "Начать",
        minutesShort = "мин",
        goalTemplate = "Цель: {n} мин",
        mahallaTitle = "Моя махалля",
        buildingsTemplate = "Зданий: {n}",
        mahallaFresh = "Махалля процветает",
        mahallaEmpty = "Первый помодоро — первое здание",
        mahallaFadedTitle = "Мы по вам скучали",
        mahallaFadedBody = "Один помодоро, и махалля оживёт",
        streakTitle = "Серия",
        daysUnit = "дн.",
        shieldsTemplate = "Щитов: {n}",
        weekTitle = "Эта неделя",
        streakEmpty = "Начните сегодня — серия начнётся здесь"
    )
)

private val EnglishHomeWidgetStrings = HomeWidgetStrings(
    title = "Today's habits",
    streakTemplate = "{n}-day streak",
    noHabits = "No habits yet — add one in the app",
    allDone = "Well done! Everything is done today",
    today = "today",
    progressTemplate = "{done} of {total} done",
    addHabit = "Add a habit",
    extra = WidgetExtraStrings(
        focusTitle = "Focus",
        focusCta = "Start",
        minutesShort = "min",
        goalTemplate = "Goal: {n} min",
        mahallaTitle = "My mahalla",
        buildingsTemplate = "{n} buildings",
        mahallaFresh = "Your mahalla is thriving",
        mahallaEmpty = "First pomodoro, first building",
        mahallaFadedTitle = "We missed you",
        mahallaFadedBody = "One pomodoro and the mahalla comes alive again",
        streakTitle = "Streak",
        daysUnit = "days",
        shieldsTemplate = "{n} shields",
        weekTitle = "This week",
        streakEmpty = "Start today — your streak begins here"
    )
)

fun getHomeWidgetStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): HomeWidgetStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) {
            UzbekHomeWidgetStrings.run {
                HomeWidgetStrings(
                    title.toNewUzbekAlphabet(), streakTemplate.toNewUzbekAlphabet(), noHabits.toNewUzbekAlphabet(),
                    allDone.toNewUzbekAlphabet(), today.toNewUzbekAlphabet(), progressTemplate.toNewUzbekAlphabet(),
                    addHabit.toNewUzbekAlphabet(), extra.map { it.toNewUzbekAlphabet() }
                )
            }
        } else UzbekHomeWidgetStrings
        AppLanguage.RU -> RussianHomeWidgetStrings
        AppLanguage.EN -> EnglishHomeWidgetStrings
    }
