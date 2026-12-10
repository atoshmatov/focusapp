package uz.toshmatov.focus

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.toshmatov.focus.data.repository.AppBlockingRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.focus.ActiveTimerViewModel
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveTimerViewModelTest {

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    /**
     * Regression: the ViewModel is Activity-scoped and outlives a finished session. The ticker
     * must keep following later sessions, otherwise the second timer is frozen at its full value.
     */
    @Test
    fun tickerKeepsRunningForSecondSessionInSameViewModel() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        val repo = SessionRepositoryImpl()
        val engine = TimerEngine(repo, AppBlockingRepositoryImpl(), FakeAppBlockingManager(), FakeNotificationScheduler(), clock, TaskRepositoryImpl())
        val vm = ActiveTimerViewModel(engine, repo)

        engine.startSession(FocusPreset.CLASSIC_POMODORO, 25)
        runCurrent()
        clock.advanceTime(3_000L); advanceTimeBy(3_100L)
        assertEquals(25 * 60_000L - 3_000L, vm.currentState.remainingMs)

        engine.endSessionEarly()
        runCurrent()

        engine.startSession(FocusPreset.CUSTOM, 5)
        runCurrent()
        assertEquals(5 * 60_000L, vm.currentState.remainingMs)
        clock.advanceTime(4_000L); advanceTimeBy(1_100L)
        assertTrue(vm.currentState.remainingMs < 5 * 60_000L, "second session must tick")
        assertEquals(5 * 60_000L - 4_000L, vm.currentState.remainingMs)

        // Stop the ticker: runTest drains the scheduler on exit and an endless 1s ticker would spin forever.
        engine.endSessionEarly()
        runCurrent()
    }
}
