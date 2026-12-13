package uz.toshmatov.focus.domain.reminder

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.toshmatov.focus.platform.NotificationScheduler
import uz.toshmatov.focus.platform.PlatformKeyValueStorage
import uz.toshmatov.focus.platform.ReminderReliability

/**
 * Runs when the user sets a reminder on a task or habit: asks for the notification permission (a no-op if already
 * granted) and, once ever, raises a hint that points to the reliability card in Settings.
 */
class ReminderOnboarding(
    private val scheduler: NotificationScheduler,
    private val reliability: ReminderReliability,
    private val storage: PlatformKeyValueStorage,
    /** Called when the permission was granted just now, so already-saved reminders get armed. */
    private val onPermissionGranted: () -> Unit = {}
) {
    private val _hintVisible = MutableStateFlow(false)
    val hintVisible: StateFlow<Boolean> = _hintVisible.asStateFlow()

    suspend fun onReminderSet() {
        if (runCatching { scheduler.requestPermission() }.getOrDefault(false)) onPermissionGranted()
        if (storage.getBoolean(KEY_HINT_SHOWN, false)) return
        if (reliability.isBatteryOptimized() || reliability.isExactAlarmMissing()) {
            storage.putBoolean(KEY_HINT_SHOWN, true)
            _hintVisible.value = true
        }
    }

    fun dismissHint() {
        _hintVisible.value = false
    }

    private companion object {
        const val KEY_HINT_SHOWN = "uz.toshmatov.focus.reminder_hint_shown"
    }
}
