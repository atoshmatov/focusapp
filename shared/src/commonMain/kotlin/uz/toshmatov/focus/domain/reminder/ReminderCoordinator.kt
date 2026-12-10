package uz.toshmatov.focus.domain.reminder

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.FocusStrings
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.NotificationScheduler
import uz.toshmatov.focus.platform.PlatformClock

/**
 * Keeps the platform alarms equal to what the data says: one reminder per habit (daily at its time) and one per
 * not-yet-done task that has a reminder. Any change (task deleted/completed/reminder removed, language change,
 * notifications switched off) is just a new emission, so stale alarms are cancelled in one place.
 */
class ReminderCoordinator(
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository,
    private val preferencesRepository: PreferencesRepository,
    private val scheduler: NotificationScheduler,
    private val clock: PlatformClock
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        combine(
            taskRepository.observeTasks(),
            habitRepository.observeHabits(),
            preferencesRepository.observePreferences()
        ) { tasks, habits, prefs ->
            if (prefs.notificationsEnabled) desiredReminders(tasks, habits, prefs.strings(), clock.currentTimeUtcMillis())
            else emptyMap()
        }.collect { sync(it) }
    }

    internal fun sync(desired: Map<String, ReminderSpec>) {
        scheduler.scheduledReminderKeys().filter { it !in desired }.forEach(scheduler::cancelReminder)
        desired.values.forEach(scheduler::scheduleReminder)
    }

    private fun UserPreferences.strings(): FocusStrings =
        getStrings(AppLanguage.entries.find { it.code == languageCode } ?: AppLanguage.UZ, uzbekNewAlphabet)
}

fun desiredReminders(
    tasks: List<TaskItem>,
    habits: List<HabitItem>,
    strings: FocusStrings,
    nowUtc: Long
): Map<String, ReminderSpec> {
    val out = LinkedHashMap<String, ReminderSpec>()
    habits.forEach { h ->
        if (parseTime(h.scheduledTime) == null) return@forEach
        val key = ReminderKind.HABIT.keyFor(h.id)
        out[key] = ReminderSpec(
            key = key, kind = ReminderKind.HABIT, refId = h.id,
            title = strings.reminderHabitNotifTitle, body = h.title,
            channelName = strings.reminderChannelName, channelDescription = strings.reminderChannelDesc,
            time = h.scheduledTime, repeat = ReminderRepeat.DAILY
        )
    }
    tasks.forEach { t ->
        val time = t.reminderTime ?: return@forEach
        if (t.isCompleted) return@forEach
        val key = ReminderKind.TASK.keyFor(t.id)
        val spec = ReminderSpec(
            key = key, kind = ReminderKind.TASK, refId = t.id,
            title = strings.reminderTaskNotifTitle, body = t.title,
            channelName = strings.reminderChannelName, channelDescription = strings.reminderChannelDesc,
            time = time, repeat = t.reminderRepeat, days = t.reminderDays, onceAtUtc = t.reminderOnceAtUtc
        )
        if (nextReminderTriggerUtc(spec, nowUtc) != null) out[key] = spec
    }
    return out
}
