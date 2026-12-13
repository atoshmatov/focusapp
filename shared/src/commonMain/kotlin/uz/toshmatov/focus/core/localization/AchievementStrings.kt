package uz.toshmatov.focus.core.localization

import uz.toshmatov.focus.domain.achievement.AchievementId
import uz.toshmatov.focus.domain.achievement.AchievementId.*

/** Title + one-line "how to earn it" of one achievement. */
data class AchievementText(val title: String, val description: String)

/** In-app texts of the achievements. Separate from [FocusStrings] (255-argument JVM limit). */
data class AchievementStrings(
    val screenTitle: String,
    val entrySubtitle: String,
    val bannerTitle: String,
    val unlockedWord: String,
    val unlockedOn: String,
    val locked: String,
    val texts: Map<AchievementId, AchievementText>
) {
    fun textOf(id: AchievementId): AchievementText = texts.getValue(id)

    fun mapAll(f: (String) -> String) = AchievementStrings(
        f(screenTitle), f(entrySubtitle), f(bannerTitle), f(unlockedWord), f(unlockedOn), f(locked),
        texts.mapValues { (_, t) -> AchievementText(f(t.title), f(t.description)) }
    )
}

private val UzbekAchievementStrings = AchievementStrings(
    screenTitle = "Yutuqlar",
    entrySubtitle = "Mahalla yutuqlari va taraqqiyot",
    bannerTitle = "Yangi yutuq!",
    unlockedWord = "ochildi",
    unlockedOn = "Ochilgan sana",
    locked = "Qulflangan",
    texts = mapOf(
        FIRST_POMODORO to AchievementText("Birinchi qadam", "Birinchi pomodoroni yakunlang"),
        POMODORO_10 to AchievementText("Ritmga kirdingiz", "10 ta pomodoro yakunlang"),
        POMODORO_50 to AchievementText("Diqqat ustasi", "50 ta pomodoro yakunlang"),
        POMODORO_100 to AchievementText("Yuzlik", "100 ta pomodoro yakunlang"),
        STREAK_3 to AchievementText("Uch kun ketma-ket", "3 kun ketma-ket diqqat jamlang"),
        STREAK_7 to AchievementText("Bir hafta", "7 kun ketma-ket diqqat jamlang"),
        STREAK_30 to AchievementText("Bir oy", "30 kun ketma-ket diqqat jamlang"),
        FIRST_BUILDING to AchievementText("Birinchi bino", "Mahallada birinchi binoni quring"),
        BUILDINGS_5 to AchievementText("Kichik mahalla", "Mahallada 5 ta bino quring"),
        ALL_HABITS_7_DAYS to AchievementText("Odatlar haftasi", "7 kun ketma-ket barcha odatlarni bajaring")
    )
)

private val RussianAchievementStrings = AchievementStrings(
    screenTitle = "Достижения",
    entrySubtitle = "Достижения махалли и прогресс",
    bannerTitle = "Новое достижение!",
    unlockedWord = "открыто",
    unlockedOn = "Дата открытия",
    locked = "Закрыто",
    texts = mapOf(
        FIRST_POMODORO to AchievementText("Первый шаг", "Завершите первый помодоро"),
        POMODORO_10 to AchievementText("Входите в ритм", "Завершите 10 помодоро"),
        POMODORO_50 to AchievementText("Мастер фокуса", "Завершите 50 помодоро"),
        POMODORO_100 to AchievementText("Сотня", "Завершите 100 помодоро"),
        STREAK_3 to AchievementText("Три дня подряд", "Фокусируйтесь 3 дня подряд"),
        STREAK_7 to AchievementText("Неделя", "Фокусируйтесь 7 дней подряд"),
        STREAK_30 to AchievementText("Месяц", "Фокусируйтесь 30 дней подряд"),
        FIRST_BUILDING to AchievementText("Первое здание", "Постройте первое здание в махалле"),
        BUILDINGS_5 to AchievementText("Маленькая махалля", "Постройте 5 зданий в махалле"),
        ALL_HABITS_7_DAYS to AchievementText("Неделя привычек", "Выполняйте все привычки 7 дней подряд")
    )
)

private val EnglishAchievementStrings = AchievementStrings(
    screenTitle = "Achievements",
    entrySubtitle = "Mahalla milestones and progress",
    bannerTitle = "New achievement!",
    unlockedWord = "unlocked",
    unlockedOn = "Unlocked on",
    locked = "Locked",
    texts = mapOf(
        FIRST_POMODORO to AchievementText("First step", "Finish your first pomodoro"),
        POMODORO_10 to AchievementText("Finding the rhythm", "Finish 10 pomodoros"),
        POMODORO_50 to AchievementText("Focus master", "Finish 50 pomodoros"),
        POMODORO_100 to AchievementText("The hundred", "Finish 100 pomodoros"),
        STREAK_3 to AchievementText("Three in a row", "Focus 3 days in a row"),
        STREAK_7 to AchievementText("A whole week", "Focus 7 days in a row"),
        STREAK_30 to AchievementText("A whole month", "Focus 30 days in a row"),
        FIRST_BUILDING to AchievementText("First building", "Build your first building in the mahalla"),
        BUILDINGS_5 to AchievementText("Little neighbourhood", "Build 5 buildings in the mahalla"),
        ALL_HABITS_7_DAYS to AchievementText("Habit week", "Complete all your habits 7 days in a row")
    )
)

private val UzbekNewAchievementStrings = UzbekAchievementStrings.mapAll { it.toNewUzbekAlphabet() }

val FocusStrings.achievements: AchievementStrings
    get() = when {
        this === RussianStrings -> RussianAchievementStrings
        this === EnglishStrings -> EnglishAchievementStrings
        this === UzbekNewAlphabetStrings -> UzbekNewAchievementStrings
        else -> UzbekAchievementStrings
    }
