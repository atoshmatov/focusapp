package uz.toshmatov.focus.platform

import kotlinx.coroutines.CompletableDeferred
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSince1970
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
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNNotificationDefaultActionIdentifier
import uz.toshmatov.focus.domain.reminder.LaunchRequests
import uz.toshmatov.focus.domain.reminder.ReminderKind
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

    /** Notification tapped (also on a cold start, where iOS delivers this right after launch): open the task/habit. */
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit
    ) {
        if (didReceiveNotificationResponse.actionIdentifier == UNNotificationDefaultActionIdentifier) {
            val request = didReceiveNotificationResponse.notification.request
            val info = request.content.userInfo
            val kind = info["kind"] as? String
            val refId = info["refId"] as? String
            if (kind != null && refId != null) {
                dispatchLaunch(kind, refId)
            } else {
                // Fallback: identifiers are "task:<id>", "habit:<id>", optionally with a "#..." slot suffix.
                val key = request.identifier.substringBefore('#')
                ReminderKind.entries.firstOrNull { key.startsWith("${it.prefix}:") }
                    ?.let { dispatchLaunch(it.name, key.removePrefix("${it.prefix}:")) }
            }
        }
        withCompletionHandler()
    }

    private fun dispatchLaunch(kind: String, refId: String) {
        if (kind == ReminderKind.TASK.name) LaunchRequests.openTask(refId) else LaunchRequests.openHabit(refId)
    }
}

// UNUserNotificationCenter keeps its delegate weakly, so hold it for the process lifetime.
private val foregroundPresenter = ForegroundPresenter()

/**
 * Must run at app start (from Swift `iOSApp.init`), before the UI exists: for a tap that launches the app, iOS
 * delivers the response only to a delegate that is already set when launching finishes.
 */
fun installNotificationDelegate() {
    UNUserNotificationCenter.currentNotificationCenter().delegate = foregroundPresenter
}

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

    private fun ids(key: String) =
        listOf(key, "$key#once") + (1..7).map { "$key#$it" } + (1..SKIP_DAYS).map { "$key#s$it" }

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
            // Today is skipped (habit done): a repeating trigger would still fire today, so arm the next days as
            // single dated notifications instead. The app re-syncs on every foreground and restores the repeat.
            ReminderRepeat.DAILY -> if (spec.notBeforeUtc != null && spec.notBeforeUtc > Clock.System.now().toEpochMilliseconds()) {
                var after = Clock.System.now().toEpochMilliseconds()
                for (i in 1..SKIP_DAYS) {
                    val at = nextReminderTriggerUtc(spec, after) ?: break
                    after = at
                    val date = NSDate.dateWithTimeIntervalSince1970(at / 1000.0)
                    val full = NSCalendar.currentCalendar.components(
                        NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay or NSCalendarUnitHour or NSCalendarUnitMinute,
                        fromDate = date
                    )
                    add("${spec.key}#s$i", UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(full, repeats = false))
                }
            } else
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
        const val SKIP_DAYS = 7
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
