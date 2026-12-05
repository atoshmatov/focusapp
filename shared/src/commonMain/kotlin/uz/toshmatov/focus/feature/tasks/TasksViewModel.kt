package uz.toshmatov.focus.feature.tasks

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.usecase.ManageTasksUseCase
import uz.toshmatov.focus.feature.tasks.mvi.TasksEffect
import uz.toshmatov.focus.feature.tasks.mvi.TasksIntent
import uz.toshmatov.focus.feature.tasks.mvi.TasksUiState
import uz.toshmatov.focus.platform.createPlatformClock

class TasksViewModel(
    private val manageTasksUseCase: ManageTasksUseCase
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
                        newTaskNote = ""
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
            is TasksIntent.SaveNewTask -> {
                val title = currentState.newTaskTitle.trim()
                if (title.isNotBlank()) {
                    viewModelScope.launch {
                        val now = createPlatformClock().currentTimeUtcMillis()
                        val newTask = TaskItem(
                            id = "task-$now",
                            title = title,
                            durationMinutes = currentState.newTaskDuration,
                            createdAtUtc = now,
                            note = currentState.newTaskNote.takeIf { it.isNotBlank() }
                        )
                        manageTasksUseCase.saveTask(newTask)
                        updateState {
                            copy(
                                isAddingTaskSheetOpen = false,
                                newTaskTitle = "",
                                newTaskNote = ""
                            )
                        }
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
