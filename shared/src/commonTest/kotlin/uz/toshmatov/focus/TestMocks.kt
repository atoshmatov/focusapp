package uz.toshmatov.focus

import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import uz.toshmatov.focus.platform.AppBlockingManager
import uz.toshmatov.focus.platform.NotificationScheduler
import uz.toshmatov.focus.platform.PlatformClock

class FakePlatformClock(
    var currentUtc: Long = 1732900000000L,
    var currentMonotonic: Long = 1000000L
) : PlatformClock {
    override fun currentTimeUtcMillis(): Long = currentUtc
    override fun monotonicTimeMillis(): Long = currentMonotonic

    fun advanceTime(durationMs: Long) {
        currentUtc += durationMs
        currentMonotonic += durationMs
    }

    fun jumpClock(utcOffsetMs: Long) {
        currentUtc += utcOffsetMs
    }
}

class FakeAppBlockingManager : AppBlockingManager {
    var isBlocking: Boolean = false
    var blockedPackages: List<String> = emptyList()
    var authStatus: BlockingAuthorizationStatus = BlockingAuthorizationStatus.AUTHORIZED

    override suspend fun requestAuthorization(): BlockingAuthorizationStatus = authStatus
    override fun getAuthorizationStatus(): BlockingAuthorizationStatus = authStatus
    override suspend fun selectApplications(): List<String> = blockedPackages
    override suspend fun getInstalledApplications(): List<uz.toshmatov.focus.domain.model.BlockableApp> =
        uz.toshmatov.focus.domain.model.AppBlockingConfig.defaultDistractingApps()
    override suspend fun startBlocking(packageNames: List<String>, durationMs: Long): Boolean {
        blockedPackages = packageNames
        isBlocking = true
        return true
    }
    override suspend fun stopBlocking(): Boolean {
        isBlocking = false
        return true
    }
    override fun getBlockingStatus(): Boolean = isBlocking
}

class FakeNotificationScheduler : NotificationScheduler {
    val scheduled = mutableListOf<String>()

    override fun scheduleSessionCompletion(sessionId: String, title: String, body: String, channelName: String, channelDescription: String, triggerAfterMs: Long) {
        scheduled.add(sessionId)
    }

    override fun cancelSessionNotification(sessionId: String) {
        scheduled.remove(sessionId)
    }

    override suspend fun requestPermission(): Boolean = true
    var permission = uz.toshmatov.focus.platform.NotificationPermissionStatus.GRANTED
    override suspend fun permissionStatus() = permission

    val reminders = mutableMapOf<String, uz.toshmatov.focus.domain.reminder.ReminderSpec>()
    override fun scheduleReminder(spec: uz.toshmatov.focus.domain.reminder.ReminderSpec) { reminders[spec.key] = spec }
    override fun cancelReminder(key: String) { reminders.remove(key) }
    override fun scheduledReminderKeys(): Set<String> = reminders.keys.toSet()
}

class FakeKeyValueStorage : uz.toshmatov.focus.platform.PlatformKeyValueStorage {
    private val map = mutableMapOf<String, Any>()
    override fun getString(key: String) = map[key] as? String
    override fun putString(key: String, value: String) { map[key] = value }
    override fun getBoolean(key: String, default: Boolean) = map[key] as? Boolean ?: default
    override fun putBoolean(key: String, value: Boolean) { map[key] = value }
    override fun remove(key: String) { map.remove(key) }
    override fun clear() = map.clear()
}
