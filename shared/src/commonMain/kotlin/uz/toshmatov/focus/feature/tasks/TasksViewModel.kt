package uz.toshmatov.focus.feature.tasks

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.reminder.ReminderOnboarding
import uz.toshmatov.focus.domain.reminder.nextOccurrenceOfTime
import uz.toshmatov.focus.domain.usecase.ManageTasksUseCase
import uz.toshmatov.focus.feature.tasks.mvi.TasksEffect
import uz.toshmatov.focus.feature.tasks.mvi.TasksIntent
import uz.toshmatov.focus.feature.tasks.mvi.TasksUiState
import uz.toshmatov.focus.platform.createPlatformClock

class TasksViewModel(
    private val manageTasksUseCase: ManageTasksUseCase,
    private val reminderOnboarding: ReminderOnboarding? = null
) : MviViewModel<TasksUiState, TasksIntent, TasksEffect>(TasksUiState()) {

    init {
        observeTasks()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            manageTasksUseCase.observeTasks().collect { taskList ->
                updateState { copy(tasks = taskList) }
            }
        }
    }

    override fun onIntent(intent: TasksIntent) {
        when (intent) {
            is TasksIntent.SelectTask -> {
                val newSelection = if (currentState.selectedTaskId == intent.task.id) null else intent.task.id
                updateState { copy(selectedTaskId = newSelection) }
            }
            is TasksIntent.ToggleTaskCompletion -> {
                viewModelScope.launch {
                    manageTasksUseCase.toggleTaskCompletion(intent.taskId)
                }
            }
            is TasksIntent.OpenAddTaskSheet -> {
                updateState {
                    copy(
                        isAddingTaskSheetOpen = true,
                        newTaskTitle = "",
                        newTaskDuration = 25,
                        newTaskNote = "",
                        newReminderEnabled = false,
                        newReminderTime = "09:00",
                        newReminderRepeat = ReminderRepeat.ONCE,
                        newReminderDays = listOf(1, 2, 3, 4, 5)
                    )
                }
            }
            is TasksIntent.CloseAddTaskSheet -> {
                updateState { copy(isAddingTaskSheetOpen = false) }
            }
            is TasksIntent.UpdateNewTaskTitle -> {
                updateState { copy(newTaskTitle = intent.title) }
            }
            is TasksIntent.UpdateNewTaskDuration -> {
                updateState { copy(newTaskDuration = intent.durationMinutes) }
            }
            is TasksIntent.UpdateNewTaskNote -> {
                updateState { copy(newTaskNote = intent.note) }
            }
            is TasksIntent.SetReminderEnabled -> updateState { copy(newReminderEnabled = intent.enabled) }
            is TasksIntent.SetReminderTime -> updateState { copy(newReminderTime = intent.time) }
            is TasksIntent.SetReminderRepeat -> updateState { copy(newReminderRepeat = intent.repeat) }
            is TasksIntent.ToggleReminderDay -> updateState {
                val d = newReminderDays
                copy(newReminderDays = if (intent.isoDay in d) d - intent.isoDay else (d + intent.isoDay).sorted())
            }
            is TasksIntent.SaveNewTask -> {
                val title = currentState.newTaskTitle.trim()
                if (title.isNotBlank()) {
                    viewModelScope.launch {
                        val now = createPlatformClock().currentTimeUtcMillis()
                        val st = currentState
                        // A weekly reminder with no day picked can never fire: treat it as "no reminder".
                        val hasReminder = st.newReminderEnabled &&
                            !(st.newReminderRepeat == ReminderRepeat.WEEKLY && st.newReminderDays.isEmpty())
                        val newTask = TaskItem(
                            id = "task-$now",
                            title = title,
                            durationMinutes = currentState.newTaskDuration,
                            createdAtUtc = now,
                            note = currentState.newTaskNote.takeIf { it.isNotBlank() },
                            reminderTime = st.newReminderTime.takeIf { hasReminder },
                            reminderRepeat = st.newReminderRepeat,
                            reminderDays = if (hasReminder && st.newReminderRepeat == ReminderRepeat.WEEKLY) st.newReminderDays else emptyList(),
                            reminderOnceAtUtc = if (hasReminder && st.newReminderRepeat == ReminderRepeat.ONCE) {
                                nextOccurrenceOfTime(st.newReminderTime, now)
                            } else null
                        )
                        manageTasksUseCase.saveTask(newTask)
                        updateState {
                            copy(
                                isAddingTaskSheetOpen = false,
                                newTaskTitle = "",
                                newTaskNote = ""
                            )
                        }
                        // After the sheet is closed: may show the system permission dialog / one-time hint.
                        if (hasReminder) reminderOnboarding?.onReminderSet()
                    }
                }
            }
            is TasksIntent.RequestDeleteTask -> {
                updateState { copy(taskToDeleteId = intent.taskId) }
            }
            is TasksIntent.ConfirmDeleteTask -> {
                val idToDelete = currentState.taskToDeleteId
                if (idToDelete != null) {
                    viewModelScope.launch {
                        manageTasksUseCase.deleteTask(idToDelete)
                        updateState { copy(taskToDeleteId = null) }
                    }
                }
            }
            is TasksIntent.DismissDeleteDialog -> {
                updateState { copy(taskToDeleteId = null) }
            }
        }
    }
}
