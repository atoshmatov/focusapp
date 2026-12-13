package uz.toshmatov.focus

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import uz.toshmatov.focus.core.localization.EnglishStrings
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.data.repository.PreferencesRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.reminder.ReminderCoordinator
import uz.toshmatov.focus.domain.reminder.SmartReminderDay
import uz.toshmatov.focus.domain.reminder.SmartReminderInput
import uz.toshmatov.focus.domain.reminder.SmartReminderMessage
import uz.toshmatov.focus.domain.reminder.desiredSmartReminders
import uz.toshmatov.focus.domain.reminder.planSmartReminders
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SmartReminderTest {
    private val utc = TimeZone.UTC
    private val today = LocalDate(2026, 12, 13)
    private fun at(date: LocalDate, h: Int, m: Int = 0) =
        LocalDateTime(date.year, date.month.ordinal + 1, date.day, h, m).toInstant(utc).toEpochMilliseconds()

    private fun input(
        nowMinute: Int = 12 * 60,
        lastOpen: LocalDate? = today,
        focusedToday: Boolean = false,
        habits: Int = 2,
        pending: Int = 2,
        streakRisk: Int = 0,
        daysSinceFocus: Int? = 0,
        decay: Boolean = true
    ) = SmartReminderInput(today, nowMinute, "19:00", lastOpen, focusedToday, habits, pending, streakRisk, daysSinceFocus, decay)

    private fun List<SmartReminderDay>.gaps(from: LocalDate = today) = map { from.daysUntilCompat(it.date) }
    private fun LocalDate.daysUntilCompat(o: LocalDate) = (o.toEpochDays() - toEpochDays()).toInt()

    @Test
    fun activeUserGetsOneADayForTwoWeeksThenWeeklyBackoffOnlyAfterSilence() {
        // Opened today: gaps 0,1,2 daily, then 3 and 10 (weekly), nothing after 14.
        assertEquals(listOf(0, 1, 2, 3, 10), planSmartReminders(input()).gaps())
    }

    @Test
    fun backoffFollowsDaysSinceLastOpenAndStopsAfter14() {
        // Last opened 4 days ago: gap today = 4 -> quiet; next weekly slot is gap 10 (in 6 days).
        assertEquals(listOf(6), planSmartReminders(input(lastOpen = today.minusDaysCompat(4))).gaps())
        // 14 days of silence: today is the last one; 15+ never.
        assertEquals(listOf(0), planSmartReminders(input(lastOpen = today.minusDaysCompat(10))).gaps())
        assertEquals(emptyList(), planSmartReminders(input(lastOpen = today.minusDaysCompat(15))).gaps())
        assertEquals(emptyList(), planSmartReminders(input(lastOpen = today.minusDaysCompat(40))).gaps())
    }

    private fun LocalDate.minusDaysCompat(n: Int) = LocalDate.fromEpochDays(toEpochDays() - n)

    @Test
    fun openingTheAppRestartsTheCycle() {
        val silent = planSmartReminders(input(lastOpen = today.minusDaysCompat(20)))
        assertTrue(silent.isEmpty())
        assertTrue(planSmartReminders(input(lastOpen = today)).isNotEmpty())
    }

    @Test
    fun skipsTodayWhenFocusedOrTimePassed() {
        assertTrue(0 !in planSmartReminders(input(focusedToday = true)).gaps())
        assertTrue(0 !in planSmartReminders(input(nowMinute = 19 * 60)).gaps())
        assertTrue(0 in planSmartReminders(input(nowMinute = 19 * 60 - 1)).gaps())
    }

    @Test
    fun textPriorityStreakThenMahallaThenHabits() {
        assertEquals(SmartReminderMessage.StreakAtRisk(5), planSmartReminders(input(streakRisk = 5, daysSinceFocus = 4)).first().message)
        assertEquals(SmartReminderMessage.MahallaMissesYou, planSmartReminders(input(daysSinceFocus = 4)).first().message)
        assertEquals(SmartReminderMessage.HabitsPending(2), planSmartReminders(input(daysSinceFocus = 1)).first().message)
        // Decay switched off: falls back to the habits text; no habits and no decay: nothing to say.
        assertEquals(SmartReminderMessage.HabitsPending(2), planSmartReminders(input(daysSinceFocus = 9, decay = false)).first().message)
        assertEquals(emptyList(), planSmartReminders(input(habits = 0, pending = 0, daysSinceFocus = 1, decay = false)))
    }

    @Test
    fun futureDaysProjectTheDecayAndNeverClaimAStreakRisk() {
        // Focused today (no nudge today): in 3 days the mahalla would be 3 days idle -> "misses you".
        val plan = planSmartReminders(input(focusedToday = true, pending = 0, daysSinceFocus = 0, streakRisk = 3))
        assertEquals(SmartReminderMessage.MahallaMissesYou, plan.first { it.date == LocalDate.fromEpochDays(today.toEpochDays() + 3) }.message)
        assertTrue(plan.none { it.message is SmartReminderMessage.StreakAtRisk })
        // Day 1 and 2: grace, only the generic habits line.
        assertEquals(SmartReminderMessage.HabitsPending(2), plan.first { it.date == LocalDate.fromEpochDays(today.toEpochDays() + 1) }.message)
    }

    @Test
    fun invalidTimeYieldsNothing() {
        assertEquals(emptyList(), planSmartReminders(input().copy(time = "25:99")))
    }

    // --- desiredSmartReminders (clock-driven) ---

    private val nowUtc = at(today, 12)
    private val habit = HabitItem(id = "h", title = "H")

    private fun done(session: LocalDate) = FocusSession(
        id = "s", status = SessionStatus.COMPLETED, startedAtUtc = at(session, 10), endedAtUtc = at(session, 10, 25)
    )

    private fun smart(
        prefs: UserPreferences = UserPreferences(lastAppOpenDate = today.toString()),
        sessions: List<FocusSession> = emptyList(),
        completions: List<HabitCompletion> = emptyList(),
        now: Long = nowUtc
    ) = desiredSmartReminders(listOf(habit), completions, sessions, prefs, EnglishStrings, now, utc)

    @Test
    fun specsAreOneShotAtChosenTimeWithWarmText() {
        val specs = smart(prefs = UserPreferences(dailyReminderTime = "20:30", lastAppOpenDate = today.toString()))
        val first = specs.getValue("smart:2026-12-13")
        assertEquals(at(today, 20, 30), first.onceAtUtc)
        assertEquals("Habits waiting for you today: 1", first.body)
        assertEquals(setOf("smart:2026-12-13", "smart:2026-12-14", "smart:2026-12-15", "smart:2026-12-16", "smart:2026-12-23"), specs.keys)
    }

    @Test
    fun doneHabitsAndTodaysFocusSilenceToday() {
        val focused = smart(sessions = listOf(done(today)))
        assertTrue("smart:2026-12-13" !in focused)
        val allDone = smart(completions = listOf(HabitCompletion("h", today.toString())))
        assertTrue("smart:2026-12-13" !in allDone)
    }

    @Test
    fun streakAtRiskUsesHabitStreakThroughYesterday() {
        val yesterday = LocalDate.fromEpochDays(today.toEpochDays() - 1)
        val dayBefore = LocalDate.fromEpochDays(today.toEpochDays() - 2)
        val specs = smart(completions = listOf(HabitCompletion("h", yesterday.toString()), HabitCompletion("h", dayBefore.toString())))
        assertEquals("Your 2-day streak could end today", specs.getValue("smart:2026-12-13").body)
    }

    @Test
    fun switchesTurnItOffAndDecaySwitchChangesTheText() {
        assertTrue(smart(prefs = UserPreferences(dailyReminderEnabled = false)).isEmpty())
        val lazy = listOf(done(LocalDate.fromEpochDays(today.toEpochDays() - 5)))
        val withDecay = smart(sessions = lazy)
        assertEquals("Your mahalla misses you, one pomodoro is enough", withDecay.getValue("smart:2026-12-13").body)
        val noDecay = smart(prefs = UserPreferences(lastAppOpenDate = today.toString(), mahallaDecayEnabled = false), sessions = lazy)
        assertEquals("Habits waiting for you today: 1", noDecay.getValue("smart:2026-12-13").body)
    }

    // --- coordinator wiring: fake clock, fake scheduler ---

    @Test
    fun coordinatorArmsOnlyWithNotificationsOnAndPermission() = runTest {
        val scheduler = FakeNotificationScheduler()
        val clock = FakePlatformClock(currentUtc = nowUtc)
        val coordinator = ReminderCoordinator(
            TaskRepositoryImpl(FakeKeyValueStorage()),
            HabitRepositoryImpl(FakeKeyValueStorage(), clock),
            PreferencesRepositoryImpl(FakeKeyValueStorage()), scheduler, clock,
            SessionRepositoryImpl(FakeKeyValueStorage()), utc
        )
        val prefs = UserPreferences(lastAppOpenDate = today.toString())
        coordinator.sync(coordinator.desiredNow(emptyList(), listOf(habit), prefs))
        assertNotNull(scheduler.reminders["smart:2026-12-13"])
        // Master switch off: everything (including the nudge) is disarmed.
        coordinator.sync(coordinator.desiredNow(emptyList(), listOf(habit), prefs.copy(notificationsEnabled = false)))
        assertTrue(scheduler.reminders.isEmpty())
    }
}
