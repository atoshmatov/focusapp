package uz.toshmatov.focus.core.localization

/**
 * Texts of the "notifications are turned off" Settings card. Kept out of [FocusStrings] on purpose: that data class
 * sits exactly at the JVM limit of 255 method arguments (its generated copy$default), so one more field breaks it.
 */
data class NotificationPermissionStrings(
    val title: String,
    val description: String,
    val button: String
)

private val UzbekPermissionStrings = NotificationPermissionStrings(
    title = "Bildirishnomalar oʻchirilgan",
    description = "Ilova uchun bildirishnomalar taqiqlangan, shuning uchun eslatmalar chiqmaydi. Sozlamalarda bildirishnomalarni yoqing.",
    button = "Sozlamalarni ochish"
)

private val RussianPermissionStrings = NotificationPermissionStrings(
    title = "Уведомления отключены",
    description = "Для приложения запрещены уведомления, поэтому напоминания не приходят. Включите уведомления в настройках.",
    button = "Открыть настройки"
)

private val EnglishPermissionStrings = NotificationPermissionStrings(
    title = "Notifications are turned off",
    description = "Notifications are blocked for this app, so reminders will not appear. Turn them on in system settings.",
    button = "Open settings"
)

fun getNotificationPermissionStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): NotificationPermissionStrings =
    when (language) {
        AppLanguage.UZ -> UzbekPermissionStrings.let {
            if (uzbekNewAlphabet) NotificationPermissionStrings(
                it.title.toNewUzbekAlphabet(), it.description.toNewUzbekAlphabet(), it.button.toNewUzbekAlphabet()
            ) else it
        }
        AppLanguage.RU -> RussianPermissionStrings
        AppLanguage.EN -> EnglishPermissionStrings
    }
