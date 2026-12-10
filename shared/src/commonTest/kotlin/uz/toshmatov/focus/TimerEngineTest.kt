package uz.toshmatov.focus

import kotlinx.coroutines.test.runTest
import uz.toshmatov.focus.data.repository.AppBlockingRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.model.TimingConfidence
import uz.toshmatov.focus.domain.usecase.TimerEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TimerEngineTest {

    @Test
    fun testTimerStartCalculations() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val sessionRepo = SessionRepositoryImpl()
        val blockingRepo = AppBlockingRepositoryImpl()
        val blockingManager = FakeAppBlockingManager()
        val notificationScheduler = FakeNotificationScheduler()

        val engine = TimerEngine(
            sessionRepository = sessionRepo,
            appBlockingRepository = blockingRepo,
            blockingManager = blockingManager,
            notificationScheduler = notificationScheduler,
            clock = clock,
            taskRepository = TaskRepositoryImpl()
        )

        val session = engine.startSession(
            preset = FocusPreset.CLASSIC_POMODORO,
            durationMinutes = 25,
            taskTitle = "Write Unit Tests"
        )

        assertEquals(SessionStatus.RUNNING, session.status)
        assertEquals(25 * 60 * 1000L, session.plannedDurationMs)
        assertEquals(1_000_000L, session.startedAtUtc)
        assertEquals(1_000_000L + 25 * 60 * 1000L, session.expectedEndAtUtc)

        // Advance 5 minutes
        clock.advanceTime(5 * 60 * 1000L)
        val remaining = session.calculateRemainingMs(clock.currentTimeUtcMillis())
        assertEquals(20 * 60 * 1000L, remaining)
    }

    @Test
    fun testSessionPauseAndResume() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val sessionRepo = SessionRepositoryImpl()
        val blockingRepo = AppBlockingRepositoryImpl()
        val blockingManager = FakeAppBlockingManager()
        val notificationScheduler = FakeNotificationScheduler()

        val engine = TimerEngine(
            sessionRepository = sessionRepo,
            appBlockingRepository = blockingRepo,
            blockingManager = blockingManager,
            notificationScheduler = notificationScheduler,
            clock = clock,
            taskRepository = TaskRepositoryImpl()
        )

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25)

        // Run for 10 minutes
        clock.advanceTime(10 * 60 * 1000L)

        // Pause
        val paused = engine.pauseSession()
        assertNotNull(paused)
        assertEquals(SessionStatus.PAUSED, paused.status)

        // Stay paused for 5 minutes
        clock.advanceTime(5 * 60 * 1000L)

        // While paused, remaining time should NOT decrease
        val pausedRemaining = paused.calculateRemainingMs(clock.currentTimeUtcMillis())
        assertEquals(15 * 60 * 1000L, pausedRemaining)

        // Resume
        val resumed = engine.resumeSession()
        assertNotNull(resumed)
        assertEquals(SessionStatus.RUNNING, resumed.status)
        assertEquals(5 * 60 * 1000L, resumed.accumulatedPausedMs)

        // Run another 5 minutes
        clock.advanceTime(5 * 60 * 1000L)
        val remainingAfterResume = resumed.calculateRemainingMs(clock.currentTimeUtcMillis())
        assertEquals(10 * 60 * 1000L, remainingAfterResume)
    }

    @Test
    fun testSessionReconcileAfterAppDeathOrReboot() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val sessionRepo = SessionRepositoryImpl()
        val blockingRepo = AppBlockingRepositoryImpl()
        val blockingManager = FakeAppBlockingManager()
        val notificationScheduler = FakeNotificationScheduler()

        val engine1 = TimerEngine(
            sessionRepository = sessionRepo,
            appBlockingRepository = blockingRepo,
            blockingManager = blockingManager,
            notificationScheduler = notificationScheduler,
            clock = clock,
            taskRepository = TaskRepositoryImpl()
        )

        // Start 25m session
        engine1.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25)

        // Advance past session completion (30 minutes passed while app was terminated)
        clock.advanceTime(30 * 60 * 1000L)

        // App re-launches with new engine instance but same repo
        val engine2 = TimerEngine(
            sessionRepository = sessionRepo,
            appBlockingRepository = blockingRepo,
            blockingManager = blockingManager,
            notificationScheduler = notificationScheduler,
            clock = clock,
            taskRepository = TaskRepositoryImpl()
        )

        val reconciled = engine2.reconcileActiveSession()
        assertNotNull(reconciled)
        // Should automatically detect completion without crashing
        assertEquals(SessionStatus.COMPLETED, reconciled.status)
    }

    @Test
    fun testClockJumpDetection() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L, currentMonotonic = 500_000L)
        val sessionRepo = SessionRepositoryImpl()
        val blockingRepo = AppBlockingRepositoryImpl()
        val blockingManager = FakeAppBlockingManager()
        val notificationScheduler = FakeNotificationScheduler()

        val engine = TimerEngine(
            sessionRepository = sessionRepo,
            appBlockingRepository = blockingRepo,
            blockingManager = blockingManager,
            notificationScheduler = notificationScheduler,
            clock = clock,
            taskRepository = TaskRepositoryImpl()
        )

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25)
        engine.onTick()

        // Simulate wall clock jumping backward or forward by 10 minutes unexpectedly
        clock.jumpClock(10 * 60 * 1000L)
        engine.onTick()

        val currentSession = sessionRepo.getActiveSession()
        assertNotNull(currentSession)
        assertEquals(TimingConfidence.ESTIMATED_AFTER_CLOCK_JUMP, currentSession.timingConfidence)
    }

    @Test
    fun testNaturalCompletionVsManualStopStatus() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val sessionRepo = SessionRepositoryImpl()
        val engine = TimerEngine(
            sessionRepository = sessionRepo,
            appBlockingRepository = AppBlockingRepositoryImpl(),
            blockingManager = FakeAppBlockingManager(),
            notificationScheduler = FakeNotificationScheduler(),
            clock = clock,
            taskRepository = TaskRepositoryImpl()
        )

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25)
        clock.advanceTime(25 * 60 * 1000L)
        val natural = engine.completeSession()
        assertEquals(SessionStatus.COMPLETED, natural?.status)

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25)
        clock.advanceTime(10 * 60 * 1000L)
        val manual = engine.endSessionEarly()
        assertEquals(SessionStatus.ENDED_EARLY, manual?.status)

        val history = sessionRepo.getSessionHistory().map { it.status }
        assertEquals(listOf(SessionStatus.COMPLETED, SessionStatus.ENDED_EARLY).toSet(), history.toSet())
    }

    private fun newEngine(clock: FakePlatformClock, repo: SessionRepositoryImpl) = TimerEngine(
        sessionRepository = repo,
        appBlockingRepository = AppBlockingRepositoryImpl(),
        blockingManager = FakeAppBlockingManager(),
        notificationScheduler = FakeNotificationScheduler(),
        clock = clock,
        taskRepository = TaskRepositoryImpl()
    )

    @Test
    fun testEndedEarlyCountsOnlyRealElapsedTime() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val repo = SessionRepositoryImpl()
        val engine = newEngine(clock, repo)

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25)
        clock.advanceTime(2 * 60 * 1000L)
        val ended = engine.endSessionEarly()

        assertNotNull(ended)
        assertEquals(SessionStatus.ENDED_EARLY, ended.status)
        assertEquals(2 * 60 * 1000L, ended.calculateElapsedMs(clock.currentTimeUtcMillis()))
        // Later "now" must not change the recorded elapsed time.
        clock.advanceTime(60 * 60 * 1000L)
        assertEquals(2 * 60 * 1000L, ended.calculateElapsedMs(clock.currentTimeUtcMillis()))
    }

    @Test
    fun testEndedEarlyWhilePausedExcludesPausedTime() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val repo = SessionRepositoryImpl()
        val engine = newEngine(clock, repo)

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25)
        clock.advanceTime(3 * 60 * 1000L)
        engine.pauseSession()
        clock.advanceTime(10 * 60 * 1000L)
        val ended = engine.endSessionEarly()

        assertNotNull(ended)
        assertEquals(3 * 60 * 1000L, ended.calculateElapsedMs(clock.currentTimeUtcMillis()))
    }

    @Test
    fun testCompletionCountsPomodoroExactlyOnce() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val tasks = TaskRepositoryImpl()
        tasks.clearAllTasks()
        tasks.saveTask(TaskItem(id = "t1", title = "T", durationMinutes = 25, isCompleted = false, createdAtUtc = 1L))
        val engine = TimerEngine(
            SessionRepositoryImpl(), AppBlockingRepositoryImpl(), FakeAppBlockingManager(),
            FakeNotificationScheduler(), clock, tasks
        )

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25, taskId = "t1")
        clock.advanceTime(25 * 60 * 1000L)
        assertEquals(SessionStatus.COMPLETED, engine.completeSession()?.status)
        assertEquals(1, tasks.getTaskById("t1")?.completedSessionsCount)

        // A second path finishing the same session must not count again.
        assertNull(engine.completeSession())
        assertEquals(1, tasks.getTaskById("t1")?.completedSessionsCount)
    }

    @Test
    fun testEndedEarlyDoesNotCountPomodoro() = runTest {
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val tasks = TaskRepositoryImpl()
        tasks.clearAllTasks()
        tasks.saveTask(TaskItem(id = "t2", title = "T", durationMinutes = 25, isCompleted = false, createdAtUtc = 1L))
        val engine = TimerEngine(
            SessionRepositoryImpl(), AppBlockingRepositoryImpl(), FakeAppBlockingManager(),
            FakeNotificationScheduler(), clock, tasks
        )

        engine.startSession(preset = FocusPreset.CLASSIC_POMODORO, durationMinutes = 25, taskId = "t2")
        clock.advanceTime(5 * 60 * 1000L)
        engine.endSessionEarly()
        assertEquals(0, tasks.getTaskById("t2")?.completedSessionsCount)
    }
}
