package uz.toshmatov.focus.core.localization

import uz.toshmatov.focus.core.brand.AppBrand

/**
 * Texts of the smart daily reminder (notification bodies + its Settings card). Kept out of [FocusStrings] on purpose:
 * that data class sits exactly at the JVM limit of 255 constructor arguments.
 * Placeholders: {n} habits, {k} streak days.
 */
data class ReminderStrings(
    val notificationTitle: String,
    val habitsPending: String,
    val streakAtRisk: String,
    val mahallaMissesYou: String,
    val dailyReminderTitle: String,
    val dailyReminderDesc: String,
    val reminderTimeLabel: String,
    val mahallaDecayTitle: String,
    val mahallaDecayDesc: String
) {
    fun mapAll(f: (String) -> String) = ReminderStrings(
        f(notificationTitle), f(habitsPending), f(streakAtRisk), f(mahallaMissesYou),
        f(dailyReminderTitle), f(dailyReminderDesc), f(reminderTimeLabel), f(mahallaDecayTitle), f(mahallaDecayDesc)
    )
}

private val UzbekReminderStrings = ReminderStrings(
    notificationTitle = AppBrand.APP_NAME,
    habitsPending = "Bugun {n} ta odat kutyapti",
    streakAtRisk = "{k} kunlik streak'ingiz bugun tugashi mumkin",
    mahallaMissesYou = "Mahallangiz sizni sogʻindi, 1 ta pomodoro yetadi",
    dailyReminderTitle = "Kunlik eslatma",
    dailyReminderDesc = "Kuniga koʻpi bilan bitta mehribon eslatma. Bugun fokus qilgan boʻlsangiz yuborilmaydi.",
    reminderTimeLabel = "Eslatma vaqti",
    mahallaDecayTitle = "Mahalla soʻlishi",
    mahallaDecayDesc = "Fokus qilmagan kunlarda mahalla xira tortadi. Bitta pomodoro hammasini tiklaydi."
)

private val RussianReminderStrings = ReminderStrings(
    notificationTitle = AppBrand.APP_NAME,
    habitsPending = "Сегодня вас ждут привычки: {n}",
    streakAtRisk = "Серия в {k} дн. может прерваться сегодня",
    mahallaMissesYou = "Ваша махалля скучает по вам, хватит одного помодоро",
    dailyReminderTitle = "Ежедневное напоминание",
    dailyReminderDesc = "Не больше одного мягкого напоминания в день. Если вы уже занимались сегодня, оно не придёт.",
    reminderTimeLabel = "Время напоминания",
    mahallaDecayTitle = "Увядание махалли",
    mahallaDecayDesc = "В дни без фокуса махалля тускнеет. Один помодоро возвращает всё как было."
)

private val EnglishReminderStrings = ReminderStrings(
    notificationTitle = AppBrand.APP_NAME,
    habitsPending = "Habits waiting for you today: {n}",
    streakAtRisk = "Your {k}-day streak could end today",
    mahallaMissesYou = "Your mahalla misses you, one pomodoro is enough",
    dailyReminderTitle = "Daily reminder",
    dailyReminderDesc = "At most one gentle nudge a day. It stays quiet if you already focused today.",
    reminderTimeLabel = "Reminder time",
    mahallaDecayTitle = "Mahalla fading",
    mahallaDecayDesc = "On days without focus your mahalla grows dim. One pomodoro brings it all back."
)

private val UzbekNewReminderStrings = UzbekReminderStrings.mapAll { it.toNewUzbekAlphabet() }

val FocusStrings.reminder: ReminderStrings
    get() = when {
        this === RussianStrings -> RussianReminderStrings
        this === EnglishStrings -> EnglishReminderStrings
        this === UzbekNewAlphabetStrings -> UzbekNewReminderStrings
        else -> UzbekReminderStrings
    }

/** Fills {n} / {k} (the placeholders of [ReminderStrings]). */
fun String.fillReminder(n: Int = 0, k: Int = 0): String = replace("{n}", n.toString()).replace("{k}", k.toString())
