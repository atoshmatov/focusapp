package uz.toshmatov.focus

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getDeleteConfirmStrings
import uz.toshmatov.focus.data.repository.AppBlockingRepositoryImpl
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.data.repository.PreferencesRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.reminder.ReminderOnboarding
import uz.toshmatov.focus.domain.usecase.ManageTasksUseCase
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.dashboard.DashboardViewModel
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardIntent
import uz.toshmatov.focus.feature.tasks.TasksViewModel
import uz.toshmatov.focus.feature.tasks.mvi.TasksIntent
import uz.toshmatov.focus.platform.ReminderReliability
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteConfirmTest {

    private lateinit var taskRepo: TaskRepositoryImpl
    private lateinit var habitRepo: HabitRepositoryImpl
    private lateinit var tasksVm: TasksViewModel
    private lateinit var dashboardVm: DashboardViewModel

    @BeforeTest
    fun setUp() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        taskRepo = TaskRepositoryImpl(FakeKeyValueStorage())
        taskRepo.clearAllTasks()
        taskRepo.saveTask(TaskItem(id = "t1", title = "Read", durationMinutes = 25, isCompleted = true, createdAtUtc = 1L))
        habitRepo = HabitRepositoryImpl(FakeKeyValueStorage(), clock)
        habitRepo.saveHabit(HabitItem(id = "h1", title = "Run"))
        tasksVm = TasksViewModel(ManageTasksUseCase(taskRepo))

        val sessions = SessionRepositoryImpl(FakeKeyValueStorage())
        val blocking = AppBlockingRepositoryImpl()
        val engine = TimerEngine(sessions, blocking, FakeAppBlockingManager(), FakeNotificationScheduler(), clock, taskRepo)
        val reliability = object : ReminderReliability {
            override val isApplicable = false
            override fun isBatteryOptimized() = false
            override fun isExactAlarmMissing() = false
            override fun openBatterySettings() = Unit
            override fun openExactAlarmSettings() = Unit
        }
        dashboardVm = DashboardViewModel(
            engine, sessions, taskRepo, habitRepo, blocking,
            StatsUseCase(sessions, taskRepo, clock),
            PreferencesRepositoryImpl(FakeKeyValueStorage()),
            ReminderOnboarding(FakeNotificationScheduler(), reliability, FakeKeyValueStorage())
        )
    }

    private suspend fun habitExists() = habitRepo.observeHabits().first().any { it.id == "h1" }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun taskRequestOnlyOpensDialog() = runTest {
        tasksVm.onIntent(TasksIntent.RequestDeleteTask("t1"))
        assertEquals("t1", tasksVm.currentState.taskToDeleteId)
        assertEquals(1, taskRepo.observeTasks().first().size)
    }

    @Test
    fun taskConfirmDeletes() = runTest {
        tasksVm.onIntent(TasksIntent.RequestDeleteTask("t1"))
        tasksVm.onIntent(TasksIntent.ConfirmDeleteTask)
        assertEquals(0, taskRepo.observeTasks().first().size)
        assertNull(tasksVm.currentState.taskToDeleteId)
    }

    @Test
    fun taskCancelKeepsIt() = runTest {
        tasksVm.onIntent(TasksIntent.RequestDeleteTask("t1"))
        tasksVm.onIntent(TasksIntent.DismissDeleteDialog)
        assertNull(tasksVm.currentState.taskToDeleteId)
        assertEquals(1, taskRepo.observeTasks().first().size)
    }

    @Test
    fun habitRequestOnlyOpensDialog() = runTest {
        dashboardVm.onIntent(DashboardIntent.RequestDeleteHabit("h1"))
        assertEquals("h1", dashboardVm.currentState.habitToDeleteId)
        assertTrue(habitExists())
    }

    @Test
    fun habitConfirmDeletes() = runTest {
        dashboardVm.onIntent(DashboardIntent.RequestDeleteHabit("h1"))
        dashboardVm.onIntent(DashboardIntent.ConfirmDeleteHabit)
        assertFalse(habitExists())
        assertNull(dashboardVm.currentState.habitToDeleteId)
    }

    @Test
    fun habitCancelKeepsIt() = runTest {
        dashboardVm.onIntent(DashboardIntent.RequestDeleteHabit("h1"))
        dashboardVm.onIntent(DashboardIntent.DismissDeleteHabit)
        assertNull(dashboardVm.currentState.habitToDeleteId)
        assertTrue(habitExists())
    }

    @Test
    fun confirmWithoutRequestDeletesNothing() = runTest {
        dashboardVm.onIntent(DashboardIntent.ConfirmDeleteHabit)
        assertTrue(habitExists())
    }

    @Test
    fun messagesContainName() {
        val uz = getDeleteConfirmStrings(AppLanguage.UZ)
        assertEquals("«Read» butunlay oʻchiriladi. Buni qaytarib boʻlmaydi.", uz.taskMessage("Read"))
        assertEquals("«Run» va uning streak tarixi oʻchiriladi. Buni qaytarib boʻlmaydi.", uz.habitMessage("Run"))
    }
}
