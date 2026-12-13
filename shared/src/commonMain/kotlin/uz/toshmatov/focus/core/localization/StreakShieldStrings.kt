package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the streak shield and the goal / milestone congratulations. Kept out of [FocusStrings] on purpose:
 * that data class sits at the JVM limit of 255 method arguments.
 * Templates carry `%d` for a number.
 */
data class StreakShieldStrings(
    /** Accessibility text of the dashboard shield badge; `%d` = shields in the bank. */
    val badgeDescriptionFormat: String,
    val savedTitle: String,
    val savedBody: String,
    val goalTitle: String,
    val goalBody: String,
    /** `%d` = streak days. */
    val milestoneTitleFormat: String,
    val milestoneBodyFormat: String,
    val dismiss: String
) {
    fun badgeDescription(count: Int) = badgeDescriptionFormat.replace("%d", count.toString())
    fun milestoneTitle(days: Int) = milestoneTitleFormat.replace("%d", days.toString())
    fun milestoneBody(days: Int) = milestoneBodyFormat.replace("%d", days.toString())

    internal fun convert(f: (String) -> String) = StreakShieldStrings(
        f(badgeDescriptionFormat), f(savedTitle), f(savedBody), f(goalTitle), f(goalBody),
        f(milestoneTitleFormat), f(milestoneBodyFormat), f(dismiss)
    )
}

private val UzbekStreakShieldStrings = StreakShieldStrings(
    badgeDescriptionFormat = "Qalqonlar: %d. Qalqon bir kunlik uzilishni kechiradi. Har 7 kunlik seriya yangi qalqon beradi, koʻpi bilan 2 ta.",
    savedTitle = "Qalqon sizni qutqardi",
    savedBody = "Bir kunni oʻtkazib yuboribsiz, lekin seriyangiz saqlanib qoldi. Bugun davom ettiramizmi?",
    goalTitle = "Bugungi maqsadga yetdingiz!",
    goalBody = "Ajoyib ish. Mahalla sizdan mamnun.",
    milestoneTitleFormat = "%d kunlik seriya!",
    milestoneBodyFormat = "Ketma-ket %d kun diqqat bilan ishladingiz. Tabriklaymiz!",
    dismiss = "Rahmat"
)

private val RussianStreakShieldStrings = StreakShieldStrings(
    badgeDescriptionFormat = "Щиты: %d. Щит прощает один пропущенный день. Каждые 7 дней серии дают новый щит, максимум 2.",
    savedTitle = "Щит вас выручил",
    savedBody = "Вы пропустили день, но серия сохранилась. Продолжим сегодня?",
    goalTitle = "Цель на сегодня выполнена!",
    goalBody = "Отличная работа. Махалля вами довольна.",
    milestoneTitleFormat = "Серия: %d дн.!",
    milestoneBodyFormat = "%d дней подряд вы были сосредоточены. Поздравляем!",
    dismiss = "Спасибо"
)

private val EnglishStreakShieldStrings = StreakShieldStrings(
    badgeDescriptionFormat = "Shields: %d. A shield forgives one missed day. Every 7 days of streak earns a new one, up to 2.",
    savedTitle = "Your shield saved you",
    savedBody = "You missed a day, but your streak is safe. Shall we carry on today?",
    goalTitle = "Daily goal reached!",
    goalBody = "Lovely work. Your mahalla is proud of you.",
    milestoneTitleFormat = "%d-day streak!",
    milestoneBodyFormat = "%d days in a row of steady focus. Congratulations!",
    dismiss = "Thanks"
)

fun getStreakShieldStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): StreakShieldStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekStreakShieldStrings.convert(String::toNewUzbekAlphabet) else UzbekStreakShieldStrings
        AppLanguage.RU -> RussianStreakShieldStrings
        AppLanguage.EN -> EnglishStreakShieldStrings
    }

@Composable
fun rememberStreakShieldStrings(): StreakShieldStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getStreakShieldStrings(language.language, language.uzbekNewAlphabet) }
}
