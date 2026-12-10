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
                        editingTaskId = null,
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
            is TasksIntent.OpenEditTaskSheet -> {
                val task = currentState.tasks.find { it.id == intent.taskId } ?: return
                updateState {
                    copy(
                        isAddingTaskSheetOpen = true,
                        editingTaskId = task.id,
                        newTaskTitle = task.title,
                        newTaskDuration = task.durationMinutes,
                        newTaskNote = task.note.orEmpty(),
                        newReminderEnabled = task.reminderTime != null,
                        newReminderTime = task.reminderTime ?: "09:00",
                        newReminderRepeat = task.reminderRepeat,
                        newReminderDays = task.reminderDays.ifEmpty { listOf(1, 2, 3, 4, 5) }
                    )
                }
            }
            is TasksIntent.CloseAddTaskSheet -> {
                updateState { copy(isAddingTaskSheetOpen = false, editingTaskId = null) }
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
                val st = currentState
                if (st.newTaskTitle.isNotBlank()) {
                    viewModelScope.launch {
                        val now = createPlatformClock().currentTimeUtcMillis()
                        val existing = st.editingTaskId?.let { id -> st.tasks.find { it.id == id } }
                        val task = buildTaskFromForm(st, existing, now)
                        manageTasksUseCase.saveTask(task)
                        updateState {
                            copy(
                                isAddingTaskSheetOpen = false,
                                editingTaskId = null,
                                newTaskTitle = "",
                                newTaskNote = ""
                            )
                        }
                        // After the sheet is closed: may show the system permission dialog / one-time hint.
                        if (task.reminderTime != null) reminderOnboarding?.onReminderSet()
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

/**
 * Builds the task to save from the sheet's form. With [existing] (edit mode) identity and progress
 * (id, completion, pomodoro count, timestamps) are kept; only the form fields are replaced.
 */
internal fun buildTaskFromForm(st: TasksUiState, existing: TaskItem?, now: Long): TaskItem {
    // A weekly reminder with no day picked can never fire: treat it as "no reminder".
    val hasReminder = st.newReminderEnabled &&
        !(st.newReminderRepeat == ReminderRepeat.WEEKLY && st.newReminderDays.isEmpty())
    val repeat = if (hasReminder) st.newReminderRepeat else ReminderRepeat.ONCE
    val onceAt = when {
        !hasReminder || repeat != ReminderRepeat.ONCE -> null
        // Untouched ONCE reminder: keep its instant, so a plain title edit doesn't push a fired one to tomorrow.
        existing != null && existing.reminderTime == st.newReminderTime &&
            existing.reminderRepeat == ReminderRepeat.ONCE && existing.reminderOnceAtUtc != null -> existing.reminderOnceAtUtc
        else -> nextOccurrenceOfTime(st.newReminderTime, now)
    }
    val base = existing ?: TaskItem(id = "task-$now", title = "", createdAtUtc = now)
    return base.copy(
        title = st.newTaskTitle.trim(),
        durationMinutes = st.newTaskDuration,
        note = st.newTaskNote.takeIf { it.isNotBlank() },
        reminderTime = st.newReminderTime.takeIf { hasReminder },
        reminderRepeat = repeat,
        reminderDays = if (hasReminder && repeat == ReminderRepeat.WEEKLY) st.newReminderDays else emptyList(),
        reminderOnceAtUtc = onceAt
    )
}
