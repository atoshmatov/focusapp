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
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.NotificationPermissionStatus
import uz.toshmatov.focus.platform.NotificationScheduler
import uz.toshmatov.focus.platform.PlatformClock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import uz.toshmatov.focus.core.localization.fillReminder
import uz.toshmatov.focus.core.localization.reminder
import uz.toshmatov.focus.domain.usecase.StreakCalculator
import uz.toshmatov.focus.feature.mahalla.daysSinceLastFocus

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
    private val clock: PlatformClock,
    private val sessionRepository: SessionRepository,
    private val zone: TimeZone = TimeZone.currentSystemDefault()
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
            // History changes (a focus ended) and refresh() both re-plan.
            sessionRepository.observeSessionHistory().combine(refreshTick) { sessions, _ -> sessions }
        ) { tasks, habits, completions, prefs, sessions ->
            // The UI is alive, so the app is open: remember today (it restarts the daily nudge's back-off).
            desiredNow(tasks, habits, recordAppOpen(prefs), completions, sessions)
        }.collect { sync(it) }
    }

    private suspend fun recordAppOpen(prefs: UserPreferences): UserPreferences {
        val today = clock.today(zone).toString()
        if (prefs.lastAppOpenDate == today) return prefs
        val next = preferencesRepository.getPreferences().copy(lastAppOpenDate = today)
        preferencesRepository.updatePreferences(next)
        return next
    }

    /** What should be armed right now: nothing while notifications are off or the OS permission is not granted. */
    internal suspend fun desiredNow(
        tasks: List<TaskItem>,
        habits: List<HabitItem>,
        prefs: UserPreferences,
        completions: List<HabitCompletion> = emptyList(),
        sessions: List<FocusSession> = emptyList()
    ): Map<String, ReminderSpec> {
        val granted = runCatching { scheduler.permissionStatus() }
            .getOrDefault(NotificationPermissionStatus.GRANTED) == NotificationPermissionStatus.GRANTED
        if (!prefs.notificationsEnabled || !granted) return emptyMap()
        val strings = prefs.strings()
        val now = clock.currentTimeUtcMillis()
        return desiredReminders(tasks, habits, strings, now, completions, zone) +
            desiredSmartReminders(habits, completions, sessions, prefs, strings, now, zone)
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

private fun PlatformClock.today(zone: TimeZone): LocalDate =
    Instant.fromEpochMilliseconds(currentTimeUtcMillis()).toLocalDateTime(zone).date

/**
 * The smart daily nudge as one-shot reminders (key `smart:<date>`), planned from the current state by
 * [planSmartReminders]. Re-run whenever the app opens or a focus ends, so nothing needs a background job.
 */
fun desiredSmartReminders(
    habits: List<HabitItem>,
    completions: List<HabitCompletion>,
    sessions: List<FocusSession>,
    prefs: UserPreferences,
    strings: FocusStrings,
    nowUtc: Long,
    zone: TimeZone = TimeZone.currentSystemDefault()
): Map<String, ReminderSpec> {
    if (!prefs.dailyReminderEnabled) return emptyMap()
    val nowLocal = Instant.fromEpochMilliseconds(nowUtc).toLocalDateTime(zone)
    val today = nowLocal.date
    val doneToday = completions.filter { it.date == today.toString() }.map { it.habitId }.toSet()
    val doneDates = completions.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }.toSet()
    val streak = StreakCalculator.currentStreak(doneDates, today)
    val daysSinceFocus = daysSinceLastFocus(sessions, today, zone)
    val plan = planSmartReminders(
        SmartReminderInput(
            today = today,
            nowMinuteOfDay = nowLocal.hour * 60 + nowLocal.minute,
            time = prefs.dailyReminderTime,
            lastOpenDate = prefs.lastAppOpenDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            focusedToday = daysSinceFocus == 0,
            totalHabits = habits.size,
            habitsPendingToday = habits.count { it.id !in doneToday },
            // Streak is only "at risk" while it is alive through yesterday and today has no habit yet.
            streakAtRiskDays = if (streak >= SMART_STREAK_MIN_DAYS && today !in doneDates) streak else 0,
            daysSinceLastFocus = daysSinceFocus,
            decayEnabled = prefs.mahallaDecayEnabled
        )
    )
    val texts = strings.reminder
    return plan.associate { day ->
        val key = ReminderKind.SMART.keyFor(day.date.toString())
        val body = when (val m = day.message) {
            is SmartReminderMessage.HabitsPending -> texts.habitsPending.fillReminder(n = m.count)
            is SmartReminderMessage.StreakAtRisk -> texts.streakAtRisk.fillReminder(k = m.streakDays)
            SmartReminderMessage.MahallaMissesYou -> texts.mahallaMissesYou
        }
        val at = smartInstant(day.date, prefs.dailyReminderTime, zone)
        key to ReminderSpec(
            key = key, kind = ReminderKind.SMART, refId = day.date.toString(),
            title = texts.notificationTitle, body = body,
            channelName = strings.reminderChannelName, channelDescription = strings.reminderChannelDesc,
            time = prefs.dailyReminderTime, repeat = ReminderRepeat.ONCE, onceAtUtc = at
        )
    }
}

private const val SMART_STREAK_MIN_DAYS = 2

private fun smartInstant(date: LocalDate, time: String, zone: TimeZone): Long {
    val (h, m) = parseTime(time) ?: (19 to 0)
    return LocalDateTime(date.year, date.month.ordinal + 1, date.day, h, m).toInstant(zone).toEpochMilliseconds()
}
