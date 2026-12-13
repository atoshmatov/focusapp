package uz.toshmatov.focus.platform

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.domain.reminder.ReminderKind
import uz.toshmatov.focus.domain.reminder.ReminderSpec
import uz.toshmatov.focus.domain.reminder.nextReminderTriggerUtc

/**
 * Task/habit reminders on AlarmManager. Every armed reminder is also kept in a small registry (SharedPreferences),
 * so the receivers can show it, re-arm the next occurrence, and restore everything after a reboot without the
 * app (or Koin) running.
 */
internal object ReminderAlarms {
    const val CHANNEL_ID = "focus_reminders_channel"
    const val EXTRA_KEY = "extra_reminder_key"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_HABIT_ID = "extra_habit_id"

    private const val PREFS = "focus_reminders"
    private const val SPECS = "specs"
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = MapSerializer(String.serializer(), ReminderSpec.serializer())

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun load(context: Context): Map<String, ReminderSpec> = try {
        prefs(context).getString(SPECS, null)?.let { json.decodeFromString(serializer, it) } ?: emptyMap()
    } catch (_: Exception) {
        emptyMap()
    }

    private fun save(context: Context, map: Map<String, ReminderSpec>) {
        prefs(context).edit().putString(SPECS, json.encodeToString(serializer, map)).apply()
    }

    /** Alarm identity: unique data URI per key, so task and habit alarms can never replace each other. */
    private fun alarmIntent(context: Context, key: String) =
        Intent(context, ReminderReceiver::class.java).apply {
            data = Uri.parse("focus://reminder/$key")
            putExtra(EXTRA_KEY, key)
        }

    private fun pending(context: Context, key: String, flags: Int): PendingIntent? =
        PendingIntent.getBroadcast(context, key.hashCode(), alarmIntent(context, key), flags or PendingIntent.FLAG_IMMUTABLE)

    @Synchronized
    fun schedule(context: Context, spec: ReminderSpec) {
        save(context, load(context) + (spec.key to spec))
        arm(context, spec)
    }

    @Synchronized
    fun cancel(context: Context, key: String) {
        save(context, load(context) - key)
        disarm(context, key)
    }

    fun keys(context: Context): Set<String> = load(context).keys

    /** Arms the next occurrence; drops the reminder when it has none (a ONCE that already fired). */
    private fun arm(context: Context, spec: ReminderSpec) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val at = nextReminderTriggerUtc(spec, System.currentTimeMillis())
        if (at == null) {
            save(context, load(context) - spec.key)
            disarm(context, spec.key)
            return
        }
        val pi = pending(context, spec.key, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            else alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    private fun disarm(context: Context, key: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        pending(context, key, PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    /** Boot, app update, clock/timezone change, exact-alarm permission change: arm everything again. */
    @Synchronized
    fun rearmAll(context: Context) {
        load(context).values.forEach { arm(context, it) }
    }

    /** Alarm fired: re-arm first (so a crash while posting cannot lose the series), then post. */
    @Synchronized
    fun onFired(context: Context, key: String) {
        val spec = load(context)[key] ?: return
        arm(context, spec)
        // Safety net: the habit was completed today (spec carries the skip window), so this occurrence is dropped.
        if (spec.notBeforeUtc?.let { System.currentTimeMillis() < it } == true) return
        show(context, spec)
    }

    private fun show(context: Context, spec: ReminderSpec) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (!manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, spec.channelName, NotificationManager.IMPORTANCE_HIGH).apply {
                    description = spec.channelDescription
                }
            )
        }
        // Tap: open the app; a task reminder carries the task id so the focus screen preselects it.
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (spec.kind == ReminderKind.TASK) putExtra(EXTRA_TASK_ID, spec.refId)
            else putExtra(EXTRA_HABIT_ID, spec.refId)
        }
        val contentIntent = open?.let {
            PendingIntent.getActivity(
                context, spec.key.hashCode(), it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, CHANNEL_ID)
        else @Suppress("DEPRECATION") Notification.Builder(context)
        builder.setContentTitle(spec.title)
            .setContentText(spec.body)
            .setSmallIcon(uz.toshmatov.focus.shared.R.drawable.ic_stat_tomatree)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
        contentIntent?.let(builder::setContentIntent)
        manager.notify("reminder:${spec.key}".hashCode(), builder.build())
    }
}
