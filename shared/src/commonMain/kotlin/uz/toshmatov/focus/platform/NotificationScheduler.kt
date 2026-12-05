package uz.toshmatov.focus.platform

interface NotificationScheduler {
    fun scheduleSessionCompletion(
        sessionId: String,
        title: String,
        body: String,
        triggerAfterMs: Long
    )
    fun cancelSessionNotification(sessionId: String)
    suspend fun requestPermission(): Boolean
}

expect fun createPlatformNotificationScheduler(): NotificationScheduler
