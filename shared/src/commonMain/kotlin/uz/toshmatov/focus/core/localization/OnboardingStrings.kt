package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the first-run onboarding pager (three pages: pomodoro, habits, tasks) and the Settings entry that
 * replays it. Kept out of [FocusStrings] on purpose: that data class sits at the JVM limit of 255 method
 * arguments (see [HabitIconStrings]).
 */
data class OnboardingStrings(
    val skip: String,
    val next: String,
    val start: String,
    val pomodoroTitle: String,
    val pomodoroBody: String,
    val habitsTitle: String,
    val habitsBody: String,
    val tasksTitle: String,
    val tasksBody: String,
    val replayTitle: String,
    val replayDescription: String
) {
    /** Page titles in pager order. */
    val titles: List<String> get() = listOf(pomodoroTitle, habitsTitle, tasksTitle)

    /** Page bodies in pager order. */
    val bodies: List<String> get() = listOf(pomodoroBody, habitsBody, tasksBody)

    internal fun convert(f: (String) -> String) = OnboardingStrings(
        f(skip), f(next), f(start),
        f(pomodoroTitle), f(pomodoroBody), f(habitsTitle), f(habitsBody), f(tasksTitle), f(tasksBody),
        f(replayTitle), f(replayDescription)
    )
}

private val UzbekOnboardingStrings = OnboardingStrings(
    skip = "Oʻtkazib yuborish",
    next = "Davom etish",
    start = "Boshlash",
    pomodoroTitle = "Pomodoro — ilovaning yuragi",
    pomodoroBody = "25 daqiqa faqat bitta ish ustida diqqat bilan ishlaysiz, soʻng qisqa tanaffus qilasiz. Shu ritm charchatmaydi va ishni oldinga siljitadi.",
    habitsTitle = "Odatlar — har kuni takrorlanadi",
    habitsBody = "Odat har kuni qaytariladigan kichik ish: suv ichish, kitob oʻqish. Har kuni bajarsangiz, ketma-ket kunlar soni (streak) oshib boradi.",
    tasksTitle = "Vazifalar — bir martalik ishlar",
    tasksBody = "Vazifa bir marta bajariladigan ish. Unga kerakli pomodorolar sonini belgilang va ish tugaguncha shu pomodorolar bilan ishlang.",
    replayTitle = "Tanishuvni qayta koʻrish",
    replayDescription = "Ilova qanday ishlashi haqidagi qisqa tanishuvni yana bir bor oching."
)

private val RussianOnboardingStrings = OnboardingStrings(
    skip = "Пропустить",
    next = "Далее",
    start = "Начать",
    pomodoroTitle = "Помодоро — сердце приложения",
    pomodoroBody = "25 минут вы работаете только над одним делом, затем делаете короткий перерыв. Такой ритм не утомляет и двигает дело вперёд.",
    habitsTitle = "Привычки — каждый день",
    habitsBody = "Привычка — это небольшое дело, которое повторяется каждый день: выпить воды, почитать. Чем дольше вы не пропускаете, тем длиннее серия дней (streak).",
    tasksTitle = "Задачи — разовые дела",
    tasksBody = "Задача выполняется один раз. Укажите, сколько помодоро нужно на неё, и работайте с ними, пока задача не будет готова.",
    replayTitle = "Пройти знакомство ещё раз",
    replayDescription = "Откройте короткое знакомство с приложением снова."
)

private val EnglishOnboardingStrings = OnboardingStrings(
    skip = "Skip",
    next = "Next",
    start = "Get started",
    pomodoroTitle = "Pomodoro is the heart of the app",
    pomodoroBody = "Work on one thing for 25 focused minutes, then take a short break. This rhythm keeps you fresh and gets things done.",
    habitsTitle = "Habits repeat every day",
    habitsBody = "A habit is a small thing you repeat daily, like drinking water or reading. Do it every day and your streak of days keeps growing.",
    tasksTitle = "Tasks are one-time jobs",
    tasksBody = "A task is done once. Set how many pomodoros it needs and spend them on it until it is finished.",
    replayTitle = "Replay the introduction",
    replayDescription = "Open the short tour of how the app works again."
)

fun getOnboardingStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): OnboardingStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekOnboardingStrings.convert(String::toNewUzbekAlphabet) else UzbekOnboardingStrings
        AppLanguage.RU -> RussianOnboardingStrings
        AppLanguage.EN -> EnglishOnboardingStrings
    }

@Composable
fun rememberOnboardingStrings(): OnboardingStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getOnboardingStrings(language.language, language.uzbekNewAlphabet) }
}
