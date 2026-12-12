package uz.toshmatov.focus.feature.tasks.component

import uz.toshmatov.focus.core.design.icon.content
import uz.toshmatov.focus.core.design.icon.container
import uz.toshmatov.focus.core.design.icon.HabitTone
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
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
import uz.toshmatov.focus.core.localization.pomodoroProgressText
import uz.toshmatov.focus.core.localization.rememberTaskPomodoroStrings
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
    onStartPomodoro: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val taskStrings = rememberTaskPomodoroStrings()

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
            // Task checkbox: a rounded *square* (habits use a circle + daily ring), so the two read differently.
            TaskCheckbox(checked = task.isCompleted, onToggle = onToggleCompletion)

            // The 40dp target already leaves 8dp of air around the 24dp box.
            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (task.isCompleted) scheme.onSurfaceVariant.copy(alpha = 0.6f) else scheme.onSurface,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetaChip(
                        icon = FocusIcons.Timer,
                        text = "${task.durationMinutes} ${strings.minutesShort}",
                        tone = HabitTone.TEAL,
                        muted = task.isCompleted
                    )
                    if (task.reminderTime != null && !task.isCompleted && task.hasUpcomingReminder()) {
                        MetaChip(icon = FocusIcons.Bell, text = task.reminderTime, tone = HabitTone.SKY)
                    }
                    pomodoroProgressText(task.completedSessionsCount, task.targetPomodoros, taskStrings.pomodoroUnit)?.let {
                        MetaChip(icon = FocusIcons.Check, text = it, tone = HabitTone.MINT, muted = task.isCompleted)
                    }
                    if (task.focusedMinutes > 0) {
                        MetaChip(
                            icon = FocusIcons.Timer,
                            text = taskStrings.focusedTotalFormat.replace("%d", task.focusedMinutes.toString()),
                            tone = HabitTone.TEAL,
                            muted = task.isCompleted
                        )
                    }
                }
                if (onStartPomodoro != null && !task.isCompleted) {
                    Spacer(Modifier.height(8.dp))
                    StartPomodoroPill(text = taskStrings.startPomodoro, onClick = onStartPomodoro)
                }
            }

            Spacer(Modifier.width(8.dp))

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

@Composable
private fun TaskCheckbox(checked: Boolean, onToggle: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(8.dp)
    val fill by animateColorAsState(if (checked) scheme.secondary else Color.Transparent, label = "task-check-fill")
    val checkScale by animateFloatAsState(
        if (checked) 1f else 0f,
        spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "task-check"
    )
    // 44dp touch target around a 24dp box.
    Box(
        modifier = Modifier
            .size(40.dp)
            .softClickable(onClick = onToggle, shape = RoundedCornerShape(12.dp), pressedScale = 0.88f, role = Role.Checkbox),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(shape)
                .background(fill)
                .border(1.75.dp, if (checked) scheme.secondary else scheme.outline.copy(alpha = 1f), shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = FocusIcons.Check,
                contentDescription = null,
                tint = scheme.onSecondary,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                        alpha = checkScale.coerceIn(0f, 1f)
                    }
            )
        }
    }
}

/** Small tonal chip (duration / reminder / sessions). */
@Composable
private fun MetaChip(icon: ImageVector, text: String, tone: HabitTone, muted: Boolean = false) {
    val alpha = if (muted) 0.55f else 1f
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(tone.container().copy(alpha = tone.container().alpha * alpha))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tone.content().copy(alpha = alpha), modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            color = tone.content().copy(alpha = alpha),
            maxLines = 1
        )
    }
}

@Composable
private fun StartPomodoroPill(text: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(scheme.primary)
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.95f, role = Role.Button)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(FocusIcons.Play, null, tint = scheme.onPrimary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = scheme.onPrimary),
            maxLines = 1
        )
    }
}
