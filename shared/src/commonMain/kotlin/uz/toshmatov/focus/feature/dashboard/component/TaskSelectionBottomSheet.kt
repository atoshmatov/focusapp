package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.pomodoroProgressText
import uz.toshmatov.focus.core.localization.rememberTaskPomodoroStrings
import uz.toshmatov.focus.domain.model.TaskItem

@Composable
fun TaskSelectionBottomSheet(
    tasks: List<TaskItem>,
    selectedTaskId: String?,
    onSelectTask: (TaskItem) -> Unit,
    onNavigateToTasks: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val taskStrings = rememberTaskPomodoroStrings()
    val scheme = MaterialTheme.colorScheme

    FocusBottomSheet(
        onDismiss = onDismiss,
        title = strings.selectTaskTitle
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (tasks.isEmpty()) {
                FocusEmptyState(
                    icon = FocusIcons.Tasks,
                    title = strings.noTasksYet,
                    subtitle = strings.noTasksSubtitle,
                    actionLabel = "+ ${strings.newTask}",
                    onActionClick = {
                        onDismiss()
                        onNavigateToTasks()
                    },
                    verticalPadding = 20.dp
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        val isSelected = task.id == selectedTaskId
                        val cardShape = RoundedCornerShape(14.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(if (isSelected) scheme.primaryContainer.copy(alpha = 0.5f) else scheme.surface)
                                .border(1.dp, if (isSelected) scheme.primary else scheme.outline, cardShape)
                                .softClickable(
                                    onClick = { onSelectTask(task) },
                                    shape = cardShape,
                                    pressedScale = 0.95f
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = scheme.onSurface
                                        )
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${task.durationMinutes} ${strings.minutesShort}" +
                            (pomodoroProgressText(task.completedSessionsCount, task.targetPomodoros, taskStrings.pomodoroUnit)?.let { " • $it" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = scheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = FocusIcons.Check,
                                        contentDescription = null,
                                        tint = scheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            CalmPrimaryButton(
                text = strings.tasksTitle,
                onClick = onNavigateToTasks,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
