package uz.toshmatov.focus.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fires at the reminder time: shows the notification and arms the next occurrence. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra(ReminderAlarms.EXTRA_KEY) ?: return
        val pending = goAsync()
        try {
            ReminderAlarms.onFired(context.applicationContext, key)
        } finally {
            pending.finish()
        }
    }
}

/** Alarms do not survive a reboot (or an app update); the registry brings them back. */
class ReminderRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AndroidPlatformContext.init(context)
        ReminderAlarms.rearmAll(context.applicationContext)
    }
}
