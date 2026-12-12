package uz.toshmatov.focus.feature.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.FocusTopBar
import uz.toshmatov.focus.core.design.components.FocusTopBarContentOffset
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.feature.tasks.component.CreateTaskBottomSheet
import uz.toshmatov.focus.feature.tasks.component.CreateTaskFab
import uz.toshmatov.focus.feature.tasks.component.DeleteTaskConfirmDialog
import uz.toshmatov.focus.feature.tasks.component.TaskItemCard
import uz.toshmatov.focus.feature.tasks.mvi.TasksEffect
import uz.toshmatov.focus.feature.tasks.mvi.TasksIntent
import uz.toshmatov.focus.feature.tasks.mvi.TasksUiState

@Composable
fun TaskListRoute(
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: TasksViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is TasksEffect.NavigateTo -> onNavigate(effect.route)
                is TasksEffect.ShowMessage -> Unit
            }
        }
    }
    TaskListScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun TaskListScreen(
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val fabBottomOffset = navInset + 64.dp + 16.dp

    val activeTasks = state.tasks.filterNot { it.isCompleted }
    val completedTasks = state.tasks.filter { it.isCompleted }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        // 1. Tasks List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(
                top = topInset + FocusTopBarContentOffset,
                bottom = fabBottomOffset + 56.dp + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeTasks.isEmpty() && completedTasks.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        FocusEmptyState(
                            icon = FocusIcons.Tasks,
                            title = strings.noTasksYet,
                            subtitle = strings.noTasksSubtitle,
                            verticalPadding = 32.dp
                        )
                    }
                }
            }

            if (activeTasks.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.activeTasks.uppercase()} (${activeTasks.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        ),
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                    )
                }

                items(activeTasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        isSelected = state.selectedTaskId == task.id,
                        onSelect = { onIntent(TasksIntent.SelectTask(task)) },
                        onToggleCompletion = { onIntent(TasksIntent.ToggleTaskCompletion(task.id)) },
                        onEditRequest = { onIntent(TasksIntent.OpenEditTaskSheet(task.id)) },
                        onStartPomodoro = { onIntent(TasksIntent.StartPomodoro(task.id)) }
                    )
                }
            }

            if (completedTasks.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.completedTasks.uppercase()} (${completedTasks.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        ),
                        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 4.dp)
                    )
                }

                items(completedTasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        isSelected = false,
                        onSelect = { },
                        onToggleCompletion = { onIntent(TasksIntent.ToggleTaskCompletion(task.id)) },
                        onDeleteRequest = { onIntent(TasksIntent.RequestDeleteTask(task.id)) },
                        onEditRequest = { onIntent(TasksIntent.OpenEditTaskSheet(task.id)) }
                    )
                }
            }
        }

        // 2. Translucent Pinned TopBar
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to scheme.background,
                        0.80f to scheme.background.copy(alpha = 0.96f),
                        1f to scheme.background.copy(alpha = 0.85f)
                    )
                )
                .padding(top = topInset)
                .padding(vertical = 6.dp) // FocusTopBar owns its horizontal insets
        ) {
            FocusTopBar()
        }

        // 3. Floating Action Button
        CreateTaskFab(
            bottomOffset = fabBottomOffset,
            onClick = { onIntent(TasksIntent.OpenAddTaskSheet) },
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }

    // Modal BottomSheet for Creating a Task
    if (state.isAddingTaskSheetOpen) {
        CreateTaskBottomSheet(
            title = state.newTaskTitle,
            onTitleChange = { onIntent(TasksIntent.UpdateNewTaskTitle(it)) },
            durationMinutes = state.newTaskDuration,
            onDurationChange = { onIntent(TasksIntent.UpdateNewTaskDuration(it)) },
            note = state.newTaskNote,
            onNoteChange = { onIntent(TasksIntent.UpdateNewTaskNote(it)) },
            targetPomodoros = state.newTargetPomodoros,
            onTargetPomodorosChange = { onIntent(TasksIntent.SetTargetPomodoros(it)) },
            reminderTime = state.newReminderTime,
            onReminderTimeChange = { onIntent(TasksIntent.SetReminderTime(it)) },
            onReminderClear = { onIntent(TasksIntent.ClearReminder) },
            reminderRepeat = state.newReminderRepeat,
            onReminderRepeatChange = { onIntent(TasksIntent.SetReminderRepeat(it)) },
            reminderDays = state.newReminderDays,
            onReminderDayToggle = { onIntent(TasksIntent.ToggleReminderDay(it)) },
            onSave = { onIntent(TasksIntent.SaveNewTask) },
            onDismiss = { onIntent(TasksIntent.CloseAddTaskSheet) },
            isEditing = state.editingTaskId != null
        )
    }

    // Delete Task Confirmation Dialog
    val taskToDelete = state.tasks.find { it.id == state.taskToDeleteId }
    if (taskToDelete != null) {
        DeleteTaskConfirmDialog(
            taskTitle = taskToDelete.title,
            onConfirm = { onIntent(TasksIntent.ConfirmDeleteTask) },
            onDismiss = { onIntent(TasksIntent.DismissDeleteDialog) }
        )
    }
}
