package uz.toshmatov.focus.platform

import uz.toshmatov.focus.domain.reminder.ReminderSpec

interface NotificationScheduler {
    fun scheduleSessionCompletion(
        sessionId: String,
        title: String,
        body: String,
        channelName: String,
        channelDescription: String,
        triggerAfterMs: Long
    )
    fun cancelSessionNotification(sessionId: String)
    suspend fun requestPermission(): Boolean

    /** Current notification permission. Platforms that never gate on it (Android) keep the GRANTED default. */
    suspend fun permissionStatus(): NotificationPermissionStatus = NotificationPermissionStatus.GRANTED

    /** Opens this app's system notification settings (used once the user has denied the permission). */
    fun openNotificationSettings() = Unit

    /** Arms (or replaces) a timed task/habit reminder. Repeating ones re-arm themselves on the platform side. */
    fun scheduleReminder(spec: ReminderSpec)
    fun cancelReminder(key: String)
    /** Keys of reminders currently armed, so the app can cancel the ones that no longer exist. */
    fun scheduledReminderKeys(): Set<String>
}

enum class NotificationPermissionStatus { GRANTED, DENIED, NOT_DETERMINED }

/** Things that decide whether timed reminders really fire on time (battery optimization, exact alarms). */
interface ReminderReliability {
    /** false where the OS needs nothing from the user (iOS): the Settings card stays hidden. */
    val isApplicable: Boolean
    fun isBatteryOptimized(): Boolean
    fun isExactAlarmMissing(): Boolean
    fun openBatterySettings()
    fun openExactAlarmSettings()
}

expect fun createPlatformNotificationScheduler(): NotificationScheduler
expect fun createPlatformReminderReliability(): ReminderReliability
