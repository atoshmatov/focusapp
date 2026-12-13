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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.pomodoroProgressText
import uz.toshmatov.focus.core.localization.rememberTaskPomodoroStrings
import uz.toshmatov.focus.domain.model.TaskItem

@Composable
fun DashboardTaskCard(
    currentTask: TaskItem?,
    onChangeTaskClick: () -> Unit,
    onCompleteTaskClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val taskStrings = rememberTaskPomodoroStrings()

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = scheme.surface,
        borderColor = scheme.outline,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.currentTask.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = currentTask?.title ?: strings.noTaskSelected,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (currentTask != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${currentTask.durationMinutes} ${strings.minutesShort}" +
                            (pomodoroProgressText(currentTask.completedSessionsCount, currentTask.targetPomodoros, taskStrings.pomodoroUnit)?.let { " • $it" } ?: ""),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = scheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action buttons: Switch Task | Complete Task
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(scheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(1.dp, scheme.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .softClickable(
                            onClick = onChangeTaskClick,
                            shape = RoundedCornerShape(10.dp),
                            pressedScale = 0.92f
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = strings.changeTask,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary
                        )
                    )
                }

                if (currentTask != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(scheme.primaryContainer)
                            .border(1.dp, scheme.primary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .softClickable(
                                onClick = { onCompleteTaskClick(currentTask.id) },
                                shape = RoundedCornerShape(10.dp),
                                pressedScale = 0.92f
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = FocusIcons.Check,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.completeTaskAction,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
