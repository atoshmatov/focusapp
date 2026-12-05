package uz.toshmatov.focus.feature.tasks.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.TaskItem

data class TasksUiState(
    val tasks: List<TaskItem> = emptyList(),
    val selectedTaskId: String? = null,
    val isAddingTaskSheetOpen: Boolean = false,
    val taskToDeleteId: String? = null,
    val newTaskTitle: String = "",
    val newTaskDuration: Int = 25,
    val newTaskNote: String = "",
    val isLoading: Boolean = false
) : UiState
