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

    override fun scheduleSessionCompletion(sessionId: String, title: String, body: String, triggerAfterMs: Long) {
        scheduled.add(sessionId)
    }

    override fun cancelSessionNotification(sessionId: String) {
        scheduled.remove(sessionId)
    }

    override suspend fun requestPermission(): Boolean = true
}
