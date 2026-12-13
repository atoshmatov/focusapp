package uz.toshmatov.focus

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import uz.toshmatov.focus.core.localization.EnglishStrings
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.data.repository.PreferencesRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.reminder.ReminderCoordinator
import uz.toshmatov.focus.domain.reminder.ReminderSpec
import uz.toshmatov.focus.domain.reminder.desiredReminders
import uz.toshmatov.focus.domain.reminder.nextReminderTriggerUtc
import uz.toshmatov.focus.platform.NotificationPermissionStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReminderScheduleTest {
    private val utc = TimeZone.UTC
    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int) =
        LocalDateTime(y, mo, d, h, mi).toInstant(utc).toEpochMilliseconds()

    // 2026-12-10 is a Thursday.
    private val now = at(2026, 12, 10, 12, 0)

    @Test
    fun dailyIsTodayIfAheadElseTomorrow() {
        assertEquals(at(2026, 12, 10, 18, 0), nextReminderTriggerUtc("18:00", ReminderRepeat.DAILY, emptyList(), null, now, utc))
        assertEquals(at(2026, 12, 11, 9, 0), nextReminderTriggerUtc("09:00", ReminderRepeat.DAILY, emptyList(), null, now, utc))
    }

    @Test
    fun weeklyPicksNextChosenWeekday() {
        // Mon(1) and Sat(6): from Thursday noon the next is Saturday.
        assertEquals(at(2026, 12, 12, 9, 0), nextReminderTriggerUtc("09:00", ReminderRepeat.WEEKLY, listOf(1, 6), null, now, utc))
        // Only Thursday, time already passed today: next Thursday.
        assertEquals(at(2026, 12, 17, 9, 0), nextReminderTriggerUtc("09:00", ReminderRepeat.WEEKLY, listOf(4), null, now, utc))
        assertNull(nextReminderTriggerUtc("09:00", ReminderRepeat.WEEKLY, emptyList(), null, now, utc))
    }

    @Test
    fun onceFiresOnlyWhileInFuture() {
        val t = at(2026, 12, 10, 13, 0)
        assertEquals(t, nextReminderTriggerUtc("13:00", ReminderRepeat.ONCE, emptyList(), t, now, utc))
        assertNull(nextReminderTriggerUtc("13:00", ReminderRepeat.ONCE, emptyList(), t, t + 1, utc))
    }

    @Test
    fun taskAndHabitKeysNeverCollideAndDoneTasksDrop() {
        val task = TaskItem(id = "1", title = "T", createdAtUtc = 0, reminderTime = "23:00", reminderRepeat = ReminderRepeat.DAILY)
        val habit = HabitItem(id = "1", title = "H")
        val done = task.copy(id = "2", isCompleted = true)
        val noReminder = task.copy(id = "3", reminderTime = null)
        val keys = desiredReminders(listOf(task, done, noReminder), listOf(habit), EnglishStrings, now).keys
        assertEquals(setOf("task:1", "habit:1"), keys)
    }

    @Test
    fun syncCancelsRemovedAndKeepsLive() {
        val scheduler = FakeNotificationScheduler()
        val coordinator = ReminderCoordinator(
            TaskRepositoryImpl(FakeKeyValueStorage()),
            HabitRepositoryImpl(FakeKeyValueStorage(), FakePlatformClock()),
            PreferencesRepositoryImpl(FakeKeyValueStorage()), scheduler, FakePlatformClock(),
            SessionRepositoryImpl(FakeKeyValueStorage())
        )
        val task = TaskItem(id = "1", title = "T", createdAtUtc = 0, reminderTime = "23:00", reminderRepeat = ReminderRepeat.DAILY)
        coordinator.sync(desiredReminders(listOf(task), emptyList(), EnglishStrings, now))
        assertTrue("task:1" in scheduler.reminders)
        coordinator.sync(desiredReminders(listOf(task.copy(isCompleted = true)), emptyList(), EnglishStrings, now))
        assertTrue(scheduler.reminders.isEmpty())
    }

    @Test
    fun nothingIsArmedWithoutPermissionUntilGranted() = runTest {
        val scheduler = FakeNotificationScheduler().apply { permission = NotificationPermissionStatus.NOT_DETERMINED }
        val coordinator = ReminderCoordinator(
            TaskRepositoryImpl(FakeKeyValueStorage()),
            HabitRepositoryImpl(FakeKeyValueStorage(), FakePlatformClock()),
            PreferencesRepositoryImpl(FakeKeyValueStorage()), scheduler, FakePlatformClock(),
            SessionRepositoryImpl(FakeKeyValueStorage())
        )
        val task = TaskItem(id = "1", title = "T", createdAtUtc = 0, reminderTime = "23:00", reminderRepeat = ReminderRepeat.DAILY)
        val prefs = UserPreferences()
        for (status in listOf(NotificationPermissionStatus.NOT_DETERMINED, NotificationPermissionStatus.DENIED)) {
            scheduler.permission = status
            coordinator.sync(coordinator.desiredNow(listOf(task), emptyList(), prefs))
            assertTrue(scheduler.reminders.isEmpty(), "must not schedule while $status")
        }
        scheduler.permission = NotificationPermissionStatus.GRANTED
        coordinator.sync(coordinator.desiredNow(listOf(task), emptyList(), prefs))
        assertTrue("task:1" in scheduler.reminders)
        // Revoking the permission later disarms everything again.
        scheduler.permission = NotificationPermissionStatus.DENIED
        coordinator.sync(coordinator.desiredNow(listOf(task), emptyList(), prefs))
        assertTrue(scheduler.reminders.isEmpty())
    }

    private fun habitSpec(completions: List<HabitCompletion>, nowUtc: Long = now, time: String = "18:00"): ReminderSpec =
        desiredReminders(emptyList(), listOf(HabitItem(id = "h", title = "H", scheduledTime = time)), EnglishStrings, nowUtc, completions, utc)
            .getValue("habit:h")

    @Test
    fun habitDoneTodaySkipsTodayButFiresTomorrow() {
        val spec = habitSpec(listOf(HabitCompletion("h", "2026-12-10")))
        assertEquals(at(2026, 12, 11, 0, 0), spec.notBeforeUtc)
        assertEquals(at(2026, 12, 11, 18, 0), nextReminderTriggerUtc(spec, now, utc))
    }

    @Test
    fun habitNotDoneOrUndoneFiresToday() {
        // Not done today (only yesterday's completion), and "un-completed" (entry removed): today's reminder is back.
        for (completions in listOf(emptyList(), listOf(HabitCompletion("h", "2026-12-09")), listOf(HabitCompletion("other", "2026-12-10")))) {
            val spec = habitSpec(completions)
            assertNull(spec.notBeforeUtc)
            assertEquals(at(2026, 12, 10, 18, 0), nextReminderTriggerUtc(spec, now, utc))
        }
    }

    @Test
    fun habitDoneAfterItsTimeNeedsNoSkip() {
        val spec = habitSpec(listOf(HabitCompletion("h", "2026-12-10")), time = "09:00")
        assertNull(spec.notBeforeUtc)
        assertEquals(at(2026, 12, 11, 9, 0), nextReminderTriggerUtc(spec, now, utc))
    }

    @Test
    fun skippedHabitFiresNormallyOnceTomorrowArrives() {
        val spec = habitSpec(listOf(HabitCompletion("h", "2026-12-10")))
        val tomorrowMorning = at(2026, 12, 11, 8, 0)
        assertEquals(at(2026, 12, 11, 18, 0), nextReminderTriggerUtc(spec, tomorrowMorning, utc))
    }
}
