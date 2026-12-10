package uz.toshmatov.focus.feature.tasks.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.platform.createPlatformClock

@Composable
fun TaskItemCard(
    task: TaskItem,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleCompletion: () -> Unit,
    onDeleteRequest: (() -> Unit)? = null,
    onEditRequest: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onSelect,
        backgroundColor = if (isSelected) scheme.primaryContainer.copy(alpha = 0.5f) else scheme.surface,
        borderColor = if (isSelected) scheme.primary else scheme.outline,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkmark circle toggle button
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (task.isCompleted) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.4f))
                    .border(
                        width = 1.5.dp,
                        color = if (task.isCompleted) scheme.primary else scheme.outline,
                        shape = CircleShape
                    )
                    .softClickable(
                        onClick = onToggleCompletion,
                        shape = CircleShape,
                        pressedScale = 0.85f
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = FocusIcons.Check,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (task.isCompleted) scheme.onSurfaceVariant.copy(alpha = 0.6f) else scheme.onSurface,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${task.durationMinutes} ${strings.minutesShort}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = scheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    if (task.reminderTime != null && !task.isCompleted && task.hasUpcomingReminder()) {
                        Spacer(Modifier.width(8.dp))
                        Icon(FocusIcons.Bell, null, tint = scheme.primary, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = task.reminderTime,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = scheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    if (task.completedSessionsCount > 0) {
                        Text(
                            text = " • ${task.completedSessionsCount} pomodoro",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = scheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            if (onEditRequest != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.surfaceVariant.copy(alpha = 0.4f))
                        .softClickable(
                            onClick = onEditRequest,
                            shape = CircleShape,
                            pressedScale = 0.88f
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FocusIcons.Edit,
                        contentDescription = strings.editTask,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            if (onDeleteRequest != null && task.isCompleted) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.surfaceVariant.copy(alpha = 0.4f))
                        .softClickable(
                            onClick = onDeleteRequest,
                            shape = CircleShape,
                            pressedScale = 0.88f
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FocusIcons.Trash,
                        contentDescription = strings.deleteTask,
                        tint = scheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                val badgeShape = RoundedCornerShape(12.dp)
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .clip(badgeShape)
                            .background(scheme.primary)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = strings.active,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = scheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                } else if (!task.isCompleted) {
                    Box(
                        modifier = Modifier
                            .clip(badgeShape)
                            .background(scheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = strings.select,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = scheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

/** A repeating reminder always has a next time; a ONCE reminder only until it has fired. */
private fun TaskItem.hasUpcomingReminder(): Boolean =
    reminderRepeat != ReminderRepeat.ONCE ||
        (reminderOnceAtUtc ?: 0L) > createPlatformClock().currentTimeUtcMillis()
