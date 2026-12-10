package uz.toshmatov.focus.platform

import kotlinx.coroutines.CompletableDeferred
import platform.Foundation.NSDateComponents
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.reminder.ReminderSpec
import uz.toshmatov.focus.domain.reminder.nextReminderTriggerUtc
import uz.toshmatov.focus.domain.reminder.parseTime
import kotlin.time.Clock
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

/** Without a delegate iOS hides notifications while the app is in the foreground; show them as banner + sound. */
private class ForegroundPresenter : NSObject(), UNUserNotificationCenterDelegateProtocol {
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit
    ) {
        withCompletionHandler(
            UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionList or UNNotificationPresentationOptionSound
        )
    }
}

// UNUserNotificationCenter keeps its delegate weakly, so hold it for the process lifetime.
private val foregroundPresenter = ForegroundPresenter()

class IosNotificationScheduler : NotificationScheduler {
    init {
        UNUserNotificationCenter.currentNotificationCenter().delegate = foregroundPresenter
    }

    override fun scheduleSessionCompletion(
        sessionId: String,
        title: String,
        body: String,
        channelName: String,
        channelDescription: String,
        triggerAfterMs: Long
    ) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
            setSound(UNNotificationSound.defaultSound())
        }

        val seconds = (triggerAfterMs / 1000.0).coerceAtLeast(1.0)
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(seconds, repeats = false)
        val request = UNNotificationRequest.requestWithIdentifier(sessionId, content, trigger)

        center.addNotificationRequest(request) { _ ->
            // Notification scheduled
        }
    }

    override fun cancelSessionNotification(sessionId: String) {
        UNUserNotificationCenter.currentNotificationCenter()
            .removePendingNotificationRequestsWithIdentifiers(listOf(sessionId))
    }

    override suspend fun requestPermission(): Boolean {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
        val result = CompletableDeferred<Boolean>()
        center.requestAuthorizationWithOptions(options) { granted, _ -> result.complete(granted) }
        return result.await()
    }

    override suspend fun permissionStatus(): NotificationPermissionStatus {
        val result = CompletableDeferred<NotificationPermissionStatus>()
        UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
            result.complete(
                when (settings?.authorizationStatus) {
                    UNAuthorizationStatusAuthorized, UNAuthorizationStatusProvisional, UNAuthorizationStatusEphemeral ->
                        NotificationPermissionStatus.GRANTED
                    UNAuthorizationStatusDenied -> NotificationPermissionStatus.DENIED
                    else -> NotificationPermissionStatus.NOT_DETERMINED
                }
            )
        }
        return result.await()
    }

    override fun openNotificationSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url)
    }

    // Reminders. Repeating ones use calendar triggers that iOS re-fires by itself (no re-arming needed).
    private val defaults get() = NSUserDefaults.standardUserDefaults

    private fun ids(key: String) = listOf(key, "$key#once") + (1..7).map { "$key#$it" }

    override fun scheduleReminder(spec: ReminderSpec) {
        cancelRequests(spec.key)
        val center = UNUserNotificationCenter.currentNotificationCenter()
        fun content() = UNMutableNotificationContent().apply {
            setTitle(spec.title)
            setBody(spec.body)
            setSound(UNNotificationSound.defaultSound())
            setUserInfo(mapOf("kind" to spec.kind.name, "refId" to spec.refId))
        }
        fun add(id: String, trigger: platform.UserNotifications.UNNotificationTrigger) {
            center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(id, content(), trigger)) { _ -> }
        }
        val (h, m) = parseTime(spec.time) ?: return
        fun comps(isoDay: Int?) = NSDateComponents().apply {
            setHour(h.toLong()); setMinute(m.toLong())
            if (isoDay != null) setWeekday(((isoDay % 7) + 1).toLong()) // iOS: 1 = Sunday
        }
        when (spec.repeat) {
            ReminderRepeat.ONCE -> {
                val at = nextReminderTriggerUtc(spec, Clock.System.now().toEpochMilliseconds()) ?: return
                val seconds = ((at - Clock.System.now().toEpochMilliseconds()) / 1000.0).coerceAtLeast(1.0)
                add("${spec.key}#once", UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(seconds, repeats = false))
            }
            ReminderRepeat.DAILY ->
                add(spec.key, UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(comps(null), repeats = true))
            ReminderRepeat.WEEKLY -> spec.days.filter { it in 1..7 }.forEach { d ->
                add("${spec.key}#$d", UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(comps(d), repeats = true))
            }
        }
        defaults.setObject((knownKeys() + spec.key).toList(), forKey = KEYS)
    }

    private fun cancelRequests(key: String) {
        UNUserNotificationCenter.currentNotificationCenter().removePendingNotificationRequestsWithIdentifiers(ids(key))
    }

    override fun cancelReminder(key: String) {
        cancelRequests(key)
        defaults.setObject((knownKeys() - key).toList(), forKey = KEYS)
    }

    override fun scheduledReminderKeys(): Set<String> = knownKeys()

    private fun knownKeys(): Set<String> =
        (defaults.stringArrayForKey(KEYS) ?: emptyList<Any?>()).filterIsInstance<String>().toSet()

    private companion object {
        const val KEYS = "uz.toshmatov.focus.reminder_keys"
    }
}

class IosReminderReliability : ReminderReliability {
    override val isApplicable: Boolean = false
    override fun isBatteryOptimized(): Boolean = false
    override fun isExactAlarmMissing(): Boolean = false
    override fun openBatterySettings() = Unit
    override fun openExactAlarmSettings() = Unit
}

actual fun createPlatformReminderReliability(): ReminderReliability = IosReminderReliability()

actual fun createPlatformNotificationScheduler(): NotificationScheduler = IosNotificationScheduler()
