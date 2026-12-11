package uz.toshmatov.focus.domain.reminder

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.FocusStrings
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.NotificationPermissionStatus
import uz.toshmatov.focus.platform.NotificationScheduler
import uz.toshmatov.focus.platform.PlatformClock

/**
 * Keeps the platform alarms equal to what the data says: one reminder per habit (daily at its time) and one per
 * not-yet-done task that has a reminder. Any change (task deleted/completed/reminder removed, language change,
 * notifications switched off) is just a new emission, so stale alarms are cancelled in one place.
 *
 * Nothing is armed while the OS notification permission is not granted (iOS silently drops such requests);
 * [refresh] re-runs the sync after the user grants it (or enables it later in system Settings).
 */
class ReminderCoordinator(
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository,
    private val preferencesRepository: PreferencesRepository,
    private val scheduler: NotificationScheduler,
    private val clock: PlatformClock
) {
    private val refreshTick = MutableStateFlow(0)

    /** Re-checks the permission and re-arms every reminder (call after a permission grant / app returning to foreground). */
    fun refresh() {
        refreshTick.value++
    }

    fun start(scope: CoroutineScope): Job = scope.launch {
        combine(
            taskRepository.observeTasks(),
            habitRepository.observeHabits(),
            habitRepository.observeCompletions(),
            preferencesRepository.observePreferences(),
            refreshTick
        ) { tasks, habits, completions, prefs, _ -> desiredNow(tasks, habits, prefs, completions) }.collect { sync(it) }
    }

    /** What should be armed right now: nothing while notifications are off or the OS permission is not granted. */
    internal suspend fun desiredNow(
        tasks: List<TaskItem>,
        habits: List<HabitItem>,
        prefs: UserPreferences,
        completions: List<HabitCompletion> = emptyList()
    ): Map<String, ReminderSpec> {
        val granted = runCatching { scheduler.permissionStatus() }
            .getOrDefault(NotificationPermissionStatus.GRANTED) == NotificationPermissionStatus.GRANTED
        return if (prefs.notificationsEnabled && granted) {
            desiredReminders(tasks, habits, prefs.strings(), clock.currentTimeUtcMillis(), completions)
        } else emptyMap()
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
    nowUtc: Long,
    completions: List<HabitCompletion> = emptyList(),
    zone: TimeZone = TimeZone.currentSystemDefault()
): Map<String, ReminderSpec> {
    val out = LinkedHashMap<String, ReminderSpec>()
    val today = Instant.fromEpochMilliseconds(nowUtc).toLocalDateTime(zone).date
    val startOfTomorrow = today.plus(DatePeriod(days = 1)).atStartOfDayIn(zone).toEpochMilliseconds()
    habits.forEach { h ->
        if (parseTime(h.scheduledTime) == null) return@forEach
        val key = ReminderKind.HABIT.keyFor(h.id)
        val doneToday = completions.any { it.habitId == h.id && it.date == today.toString() }
        val base = ReminderSpec(
            key = key, kind = ReminderKind.HABIT, refId = h.id,
            title = strings.reminderHabitNotifTitle, body = h.title,
            channelName = strings.reminderChannelName, channelDescription = strings.reminderChannelDesc,
            time = h.scheduledTime, repeat = ReminderRepeat.DAILY
        )
        // Done today: skip today's occurrence (only matters while it is still ahead); tomorrow's stays.
        val todayStillAhead = nextReminderTriggerUtc(base, nowUtc, zone)?.let { it < startOfTomorrow } == true
        out[key] = if (doneToday && todayStillAhead) base.copy(notBeforeUtc = startOfTomorrow) else base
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
