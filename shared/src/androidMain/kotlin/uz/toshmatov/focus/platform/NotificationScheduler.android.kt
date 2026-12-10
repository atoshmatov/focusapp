package uz.toshmatov.focus.platform

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

class AndroidNotificationScheduler : NotificationScheduler {

    private val channelId = "focus_session_completion_channel"
    private val channelName = "Focus Session Alerts"

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(channelId)
            if (existing == null) {
                val channel = NotificationChannel(
                    channelId,
                    channelName,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Diqqat seansi yakunlanganda toʻliq ekranli uygʻotuvchi bildirishnoma"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 500, 250, 500)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    override fun scheduleSessionCompletion(
        sessionId: String,
        title: String,
        body: String,
        triggerAfterMs: Long
    ) {
        val context = AndroidPlatformContext.appContext ?: return
        ensureChannel(context)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SessionCompletionReceiver::class.java).apply {
            putExtra("extra_session_id", sessionId)
            putExtra("extra_title", title)
            putExtra("extra_body", body)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            sessionId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = System.currentTimeMillis() + triggerAfterMs

        // Exact alarms need SCHEDULE_EXACT_ALARM (API 31+); fall back to inexact when not granted.
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    override fun cancelSessionNotification(sessionId: String) {
        val context = AndroidPlatformContext.appContext ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SessionCompletionReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            sessionId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    /** Android 13+: asks for POST_NOTIFICATIONS through the activity (see MainActivity); older versions need nothing. */
    override suspend fun requestPermission(): Boolean {
        val context = AndroidPlatformContext.appContext ?: return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return true
        return AndroidPlatformContext.notificationPermissionRequester?.invoke() ?: false
    }

    override fun scheduleReminder(spec: uz.toshmatov.focus.domain.reminder.ReminderSpec) {
        val context = AndroidPlatformContext.appContext ?: return
        ReminderAlarms.schedule(context, spec)
    }

    override fun cancelReminder(key: String) {
        val context = AndroidPlatformContext.appContext ?: return
        ReminderAlarms.cancel(context, key)
    }

    override fun scheduledReminderKeys(): Set<String> {
        val context = AndroidPlatformContext.appContext ?: return emptySet()
        return ReminderAlarms.keys(context)
    }
}

class AndroidReminderReliability : ReminderReliability {
    override val isApplicable: Boolean = true

    override fun isBatteryOptimized(): Boolean {
        val context = AndroidPlatformContext.appContext ?: return false
        val pm = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager ?: return false
        return !pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    override fun isExactAlarmMissing(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val context = AndroidPlatformContext.appContext ?: return false
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return !am.canScheduleExactAlarms()
    }

    private fun start(intent: Intent): Boolean = try {
        val context = AndroidPlatformContext.appContext ?: return false
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: Exception) {
        false
    }

    @android.annotation.SuppressLint("BatteryLife")
    override fun openBatterySettings() {
        val context = AndroidPlatformContext.appContext ?: return
        val direct = Intent(
            android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            android.net.Uri.parse("package:${context.packageName}")
        )
        if (!start(direct)) start(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }

    override fun openExactAlarmSettings() {
        val context = AndroidPlatformContext.appContext ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        start(
            Intent(
                android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                android.net.Uri.parse("package:${context.packageName}")
            )
        )
    }
}

actual fun createPlatformNotificationScheduler(): NotificationScheduler = AndroidNotificationScheduler()

actual fun createPlatformReminderReliability(): ReminderReliability = AndroidReminderReliability()
