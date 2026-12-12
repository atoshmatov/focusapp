package uz.toshmatov.focus

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.usecase.ManageTasksUseCase
import uz.toshmatov.focus.feature.tasks.TasksViewModel
import uz.toshmatov.focus.feature.tasks.mvi.TasksIntent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TaskEditTest {

    private val original = TaskItem(
        id = "t1", title = "Old", durationMinutes = 45, isCompleted = true,
        completedSessionsCount = 3, createdAtUtc = 1_000L, completedAtUtc = 5_000L, note = "n",
        reminderTime = "08:30", reminderRepeat = ReminderRepeat.WEEKLY, reminderDays = listOf(2, 4)
    )
    private lateinit var repo: TaskRepositoryImpl
    private lateinit var vm: TasksViewModel

    @BeforeTest
    fun setUp() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repo = TaskRepositoryImpl(FakeKeyValueStorage())
        repo.clearAllTasks()
        repo.saveTask(original)
        vm = TasksViewModel(ManageTasksUseCase(repo))
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun openEditPrefillsForm() {
        vm.onIntent(TasksIntent.OpenEditTaskSheet("t1"))
        val s = vm.currentState
        assertTrue(s.isAddingTaskSheetOpen)
        assertEquals("t1", s.editingTaskId)
        assertEquals("Old", s.newTaskTitle)
        assertEquals(45, s.newTaskDuration)
        assertEquals("n", s.newTaskNote)
        assertTrue(s.newReminderEnabled)
        assertEquals("08:30", s.newReminderTime)
        assertEquals(ReminderRepeat.WEEKLY, s.newReminderRepeat)
        assertEquals(listOf(2, 4), s.newReminderDays)
    }

    @Test
    fun saveEditUpdatesFieldsAndKeepsIdentityAndProgress() = runTest {
        vm.onIntent(TasksIntent.OpenEditTaskSheet("t1"))
        vm.onIntent(TasksIntent.UpdateNewTaskTitle("  New  "))
        vm.onIntent(TasksIntent.SetReminderTime("10:15"))
        vm.onIntent(TasksIntent.SaveNewTask)

        val saved = repo.getTaskById("t1")!!
        assertEquals(1, repo.observeTasks().first().size)
        assertEquals("New", saved.title)
        assertEquals("10:15", saved.reminderTime)
        assertEquals(3, saved.completedSessionsCount)
        assertTrue(saved.isCompleted)
        assertEquals(1_000L, saved.createdAtUtc)
        assertEquals(5_000L, saved.completedAtUtc)
        assertFalse(vm.currentState.isAddingTaskSheetOpen)
        assertNull(vm.currentState.editingTaskId)
    }

    @Test
    fun disablingReminderClearsReminderFields() = runTest {
        vm.onIntent(TasksIntent.OpenEditTaskSheet("t1"))
        vm.onIntent(TasksIntent.ClearReminder)
        vm.onIntent(TasksIntent.SaveNewTask)

        val saved = repo.getTaskById("t1")!!
        assertNull(saved.reminderTime)
        assertNull(saved.reminderOnceAtUtc)
        assertEquals(emptyList(), saved.reminderDays)
        assertEquals(ReminderRepeat.ONCE, saved.reminderRepeat)
        assertEquals(3, saved.completedSessionsCount)
    }

    @Test
    fun blankTitleIsNotSaved() = runTest {
        vm.onIntent(TasksIntent.OpenEditTaskSheet("t1"))
        vm.onIntent(TasksIntent.UpdateNewTaskTitle("   "))
        vm.onIntent(TasksIntent.SaveNewTask)

        assertEquals("Old", repo.getTaskById("t1")!!.title)
        assertTrue(vm.currentState.isAddingTaskSheetOpen)
    }

    @Test
    fun closingSheetLeavesEditMode() {
        vm.onIntent(TasksIntent.OpenEditTaskSheet("t1"))
        vm.onIntent(TasksIntent.CloseAddTaskSheet)
        assertNull(vm.currentState.editingTaskId)
        vm.onIntent(TasksIntent.OpenAddTaskSheet)
        assertNull(vm.currentState.editingTaskId)
        assertEquals("", vm.currentState.newTaskTitle)
    }

    @Test
    fun pickingTimeTurnsReminderOnAndNoTimeMeansNone() = runTest {
        vm.onIntent(TasksIntent.OpenAddTaskSheet)
        assertFalse(vm.currentState.newReminderEnabled)
        vm.onIntent(TasksIntent.UpdateNewTaskTitle("A"))
        vm.onIntent(TasksIntent.SaveNewTask)
        val noReminder = repo.observeTasks().first().single { it.title == "A" }
        assertNull(noReminder.reminderTime)
        assertNull(noReminder.reminderOnceAtUtc)

        vm.onIntent(TasksIntent.OpenAddTaskSheet)
        vm.onIntent(TasksIntent.UpdateNewTaskTitle("B"))
        vm.onIntent(TasksIntent.SetReminderTime("07:45"))
        assertTrue(vm.currentState.newReminderEnabled)
        vm.onIntent(TasksIntent.SaveNewTask)
        val withReminder = repo.observeTasks().first().single { it.title == "B" }
        assertEquals("07:45", withReminder.reminderTime)
        assertTrue(withReminder.reminderOnceAtUtc != null)
    }

    @Test
    fun targetPomodorosSavedAndClamped() = runTest {
        vm.onIntent(TasksIntent.OpenAddTaskSheet)
        vm.onIntent(TasksIntent.UpdateNewTaskTitle("P"))
        vm.onIntent(TasksIntent.SetTargetPomodoros(3))
        vm.onIntent(TasksIntent.SaveNewTask)
        assertEquals(3, repo.observeTasks().first().single { it.title == "P" }.targetPomodoros)

        vm.onIntent(TasksIntent.OpenAddTaskSheet)
        vm.onIntent(TasksIntent.SetTargetPomodoros(-4))
        assertEquals(0, vm.currentState.newTargetPomodoros)
        vm.onIntent(TasksIntent.SetTargetPomodoros(999))
        assertEquals(20, vm.currentState.newTargetPomodoros)
    }

    @Test
    fun finishedSessionAddsPomodoroAndFocusedMinutes() = runTest {
        repo.incrementSessionCount("t1", 25)
        repo.incrementSessionCount("t1", 25)
        val t = repo.getTaskById("t1")!!
        assertEquals(5, t.completedSessionsCount)
        assertEquals(50, t.focusedMinutes)
    }

    @Test
    fun oldSavedTaskJsonStillLoads() {
        val json = """{"id":"x","title":"T","createdAtUtc":1}"""
        val t = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
            .decodeFromString(TaskItem.serializer(), json)
        assertEquals(0, t.targetPomodoros)
        assertEquals(0, t.focusedMinutes)
    }

    @Test
    fun progressText() {
        assertEquals("2 / 3 pomodoro", uz.toshmatov.focus.core.localization.pomodoroProgressText(2, 3, "pomodoro"))
        assertEquals("2 pomodoro", uz.toshmatov.focus.core.localization.pomodoroProgressText(2, 0, "pomodoro"))
        assertNull(uz.toshmatov.focus.core.localization.pomodoroProgressText(0, 0, "pomodoro"))
    }
}
