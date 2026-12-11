package uz.toshmatov.focus.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Texts of the notification inbox. Kept out of [FocusStrings] on purpose: that data class sits at the
 * JVM limit of 255 constructor arguments. Templates use `{n}` / `{title}` / `{min}` placeholders,
 * which the new-alphabet converter copies verbatim (user-entered titles are never converted).
 */
data class NotificationUiStrings(
    val tabInbox: String,
    val tabScheduled: String,
    val markAllRead: String,
    val allRead: String,
    /** "{n} new" */
    val unreadCount: String,
    val groupToday: String,
    val groupYesterday: String,
    val groupEarlier: String,
    val justNow: String,
    /** "{n} min ago" (Russian uses [pluralMinutes]) */
    val minutesAgo: String,
    val hoursAgo: String,
    val daysAgo: String,
    val kindTask: String,
    val kindHabit: String,
    val kindSession: String,
    val kindAchievement: String,
    val kindSystem: String,
    /** "{min}-minute focus is due" */
    val taskReminderBody: String,
    val taskReminderBodyNoTime: String,
    val habitFocusBody: String,
    val habitTodoBody: String,
    val habitDoneBody: String,
    val sessionDoneTitle: String,
    /** "{title} · {min} min of focus" */
    val sessionDoneBody: String,
    val freeFocus: String,
    /** "{n}-day streak!" */
    val streakTitle: String,
    /** "You kept “{title}” going {n} days in a row" */
    val streakBody: String,
    val testTitle: String,
    val testBody: String,
    val emptyTitle: String,
    val emptyBody: String,
    val statusTitle: String,
    val dismiss: String,
    val swipeHint: String,
) {
    fun unread(n: Int) = unreadCount.fill("n" to n.toString())
    fun taskBody(min: Int) = taskReminderBody.fill("min" to min.toString())
    fun habitFocus(min: Int) = habitFocusBody.fill("min" to min.toString())
    fun sessionBody(title: String, min: Int) = sessionDoneBody.fill("title" to title, "min" to min.toString())
    fun streak(n: Int) = streakTitle.fill("n" to n.toString())
    fun streakText(title: String, n: Int) = streakBody.fill("title" to title, "n" to n.toString())

    /** Relative time label: "just now", "5 min ago", "3 h ago", "2 d ago". */
    fun relative(elapsedMs: Long, language: AppLanguage): String {
        val minutes = (elapsedMs / 60_000L).coerceAtLeast(0L)
        return when {
            minutes < 1 -> justNow
            minutes < 60 -> minutesAgo.fill("n" to minutes.toString(), "u" to ruUnit(language, minutes, "минуту", "минуты", "минут"))
            minutes < 24 * 60 -> (minutes / 60).let { h ->
                hoursAgo.fill("n" to h.toString(), "u" to ruUnit(language, h, "час", "часа", "часов"))
            }
            else -> (minutes / (24 * 60)).let { d ->
                daysAgo.fill("n" to d.toString(), "u" to ruUnit(language, d, "день", "дня", "дней"))
            }
        }
    }

    private fun ruUnit(language: AppLanguage, n: Long, one: String, few: String, many: String): String {
        if (language != AppLanguage.RU) return ""
        val mod100 = n % 100
        val mod10 = n % 10
        return when {
            mod100 in 11..14 -> many
            mod10 == 1L -> one
            mod10 in 2..4 -> few
            else -> many
        }
    }

    private fun String.fill(vararg pairs: Pair<String, String>): String =
        pairs.fold(this) { acc, (k, v) -> acc.replace("{$k}", v) }

    internal fun convert(f: (String) -> String) = NotificationUiStrings(
        tabInbox = f(tabInbox), tabScheduled = f(tabScheduled), markAllRead = f(markAllRead), allRead = f(allRead),
        unreadCount = f(unreadCount), groupToday = f(groupToday), groupYesterday = f(groupYesterday),
        groupEarlier = f(groupEarlier), justNow = f(justNow), minutesAgo = f(minutesAgo), hoursAgo = f(hoursAgo),
        daysAgo = f(daysAgo), kindTask = f(kindTask), kindHabit = f(kindHabit), kindSession = f(kindSession),
        kindAchievement = f(kindAchievement), kindSystem = f(kindSystem), taskReminderBody = f(taskReminderBody),
        taskReminderBodyNoTime = f(taskReminderBodyNoTime), habitFocusBody = f(habitFocusBody),
        habitTodoBody = f(habitTodoBody), habitDoneBody = f(habitDoneBody), sessionDoneTitle = f(sessionDoneTitle),
        sessionDoneBody = f(sessionDoneBody), freeFocus = f(freeFocus), streakTitle = f(streakTitle),
        streakBody = f(streakBody), testTitle = f(testTitle), testBody = f(testBody), emptyTitle = f(emptyTitle),
        emptyBody = f(emptyBody), statusTitle = f(statusTitle), dismiss = f(dismiss), swipeHint = f(swipeHint),
    )
}

private val UzbekNotificationUiStrings = NotificationUiStrings(
    tabInbox = "Xabarlar",
    tabScheduled = "Rejada",
    markAllRead = "Hammasini oʻqilgan deb belgilash",
    allRead = "Hammasi oʻqilgan",
    unreadCount = "{n} ta yangi",
    groupToday = "Bugun",
    groupYesterday = "Kecha",
    groupEarlier = "Avvalroq",
    justNow = "Hozirgina",
    minutesAgo = "{n} daq oldin",
    hoursAgo = "{n} soat oldin",
    daysAgo = "{n} kun oldin",
    kindTask = "Vazifa",
    kindHabit = "Odat",
    kindSession = "Sessiya",
    kindAchievement = "Yutuq",
    kindSystem = "Tizim",
    taskReminderBody = "{min} daqiqalik diqqat vaqti keldi",
    taskReminderBodyNoTime = "Vazifani boshlash vaqti keldi",
    habitFocusBody = "{min} daqiqalik diqqat vaqti — boshlaymizmi?",
    habitTodoBody = "Bugun belgilashni unutmang",
    habitDoneBody = "Bajarildi — barakalla!",
    sessionDoneTitle = "Sessiya yakunlandi",
    sessionDoneBody = "{title} · {min} daqiqa diqqat",
    freeFocus = "Erkin diqqat",
    streakTitle = "{n} kunlik seriya!",
    streakBody = "«{title}» odatini {n} kun ketma-ket bajardingiz",
    testTitle = "Sinov bildirishnomasi",
    testBody = "Bildirishnomalar toʻgʻri ishlayapti",
    emptyTitle = "Hozircha xabar yoʻq",
    emptyBody = "Eslatmalar, yakunlangan sessiyalar va yutuqlar shu yerda paydo boʻladi",
    statusTitle = "Bildirishnomalar faol",
    dismiss = "Oʻchirish",
    swipeHint = "Oʻchirish uchun chapga suring",
)

private val RussianNotificationUiStrings = NotificationUiStrings(
    tabInbox = "Уведомления",
    tabScheduled = "Запланировано",
    markAllRead = "Прочитать все",
    allRead = "Всё прочитано",
    unreadCount = "Новых: {n}",
    groupToday = "Сегодня",
    groupYesterday = "Вчера",
    groupEarlier = "Ранее",
    justNow = "Только что",
    minutesAgo = "{n} {u} назад",
    hoursAgo = "{n} {u} назад",
    daysAgo = "{n} {u} назад",
    kindTask = "Задача",
    kindHabit = "Привычка",
    kindSession = "Сессия",
    kindAchievement = "Достижение",
    kindSystem = "Система",
    taskReminderBody = "Пора начать фокус на {min} мин",
    taskReminderBodyNoTime = "Пора приступить к задаче",
    habitFocusBody = "Время фокуса на {min} мин — начнём?",
    habitTodoBody = "Не забудьте отметить сегодня",
    habitDoneBody = "Выполнено — так держать!",
    sessionDoneTitle = "Сессия завершена",
    sessionDoneBody = "{title} · {min} мин фокуса",
    freeFocus = "Свободный фокус",
    streakTitle = "Серия {n} дн.!",
    streakBody = "Привычка «{title}» выполняется {n} дн. подряд",
    testTitle = "Тестовое уведомление",
    testBody = "Уведомления работают правильно",
    emptyTitle = "Пока нет уведомлений",
    emptyBody = "Здесь появятся напоминания, завершённые сессии и достижения",
    statusTitle = "Уведомления включены",
    dismiss = "Удалить",
    swipeHint = "Смахните влево, чтобы удалить",
)

private val EnglishNotificationUiStrings = NotificationUiStrings(
    tabInbox = "Inbox",
    tabScheduled = "Scheduled",
    markAllRead = "Mark all as read",
    allRead = "All caught up",
    unreadCount = "{n} new",
    groupToday = "Today",
    groupYesterday = "Yesterday",
    groupEarlier = "Earlier",
    justNow = "Just now",
    minutesAgo = "{n} min ago",
    hoursAgo = "{n} h ago",
    daysAgo = "{n} d ago",
    kindTask = "Task",
    kindHabit = "Habit",
    kindSession = "Session",
    kindAchievement = "Achievement",
    kindSystem = "System",
    taskReminderBody = "Time for your {min}-minute focus",
    taskReminderBodyNoTime = "Time to start this task",
    habitFocusBody = "{min}-minute focus is due — ready?",
    habitTodoBody = "Don’t forget to check it off today",
    habitDoneBody = "Done — nicely kept!",
    sessionDoneTitle = "Session complete",
    sessionDoneBody = "{title} · {min} min of focus",
    freeFocus = "Free focus",
    streakTitle = "{n}-day streak!",
    streakBody = "You kept “{title}” going {n} days in a row",
    testTitle = "Test notification",
    testBody = "Notifications are working",
    emptyTitle = "No notifications yet",
    emptyBody = "Reminders, finished sessions and achievements will show up here",
    statusTitle = "Notifications are on",
    dismiss = "Dismiss",
    swipeHint = "Swipe left to dismiss",
)

fun getNotificationUiStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): NotificationUiStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) {
            UzbekNotificationUiStrings.convert(String::toNewUzbekAlphabet)
        } else {
            UzbekNotificationUiStrings
        }
        AppLanguage.RU -> RussianNotificationUiStrings
        AppLanguage.EN -> EnglishNotificationUiStrings
    }

/** Strings for the current [LocalLanguageSelection]. */
@Composable
fun rememberNotificationUiStrings(): NotificationUiStrings {
    val selection = LocalLanguageSelection.current
    return remember(selection) { getNotificationUiStrings(selection.language, selection.uzbekNewAlphabet) }
}
