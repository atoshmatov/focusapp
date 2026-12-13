package uz.toshmatov.focus.core.localization

/** In-app texts of the mahalla fading and reviving. Separate from [FocusStrings] (255-argument JVM limit). */
data class MahallaDecayStrings(
    val missYouTitle: String,
    val missYouBody: String,
    val revivedTitle: String,
    val revivedBody: String
) {
    fun mapAll(f: (String) -> String) = MahallaDecayStrings(f(missYouTitle), f(missYouBody), f(revivedTitle), f(revivedBody))
}

private val UzbekDecayStrings = MahallaDecayStrings(
    missYouTitle = "Sizni sogʻindik",
    missYouBody = "Bitta pomodoro, mahalla yana jonlanadi",
    revivedTitle = "Mahalla jonlandi!",
    revivedBody = "Chiroqlar yondi, daraxtlar yashnadi"
)

private val RussianDecayStrings = MahallaDecayStrings(
    missYouTitle = "Мы по вам скучали",
    missYouBody = "Один помодоро, и махалля оживёт",
    revivedTitle = "Махалля ожила!",
    revivedBody = "Огни зажглись, деревья зазеленели"
)

private val EnglishDecayStrings = MahallaDecayStrings(
    missYouTitle = "We missed you",
    missYouBody = "One pomodoro and the mahalla comes alive again",
    revivedTitle = "Your mahalla is alive again!",
    revivedBody = "The lamps are lit and the trees are green"
)

private val UzbekNewDecayStrings = UzbekDecayStrings.mapAll { it.toNewUzbekAlphabet() }

val FocusStrings.decay: MahallaDecayStrings
    get() = when {
        this === RussianStrings -> RussianDecayStrings
        this === EnglishStrings -> EnglishDecayStrings
        this === UzbekNewAlphabetStrings -> UzbekNewDecayStrings
        else -> UzbekDecayStrings
    }
