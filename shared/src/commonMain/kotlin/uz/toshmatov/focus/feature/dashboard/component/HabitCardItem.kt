package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.HabitType

@Composable
fun HabitCardItem(
    habit: HabitItem,
    onStartFocus: () -> Unit,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    val habitIcon: ImageVector = when (habit.iconType) {
        "book" -> FocusIcons.Book
        "code" -> FocusIcons.Code
        "globe" -> FocusIcons.Globe
        "heart" -> FocusIcons.Heart
        else -> FocusIcons.Sparkle
    }

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = if (habit.isCompletedToday) scheme.primaryContainer.copy(alpha = 0.25f) else scheme.surface,
        borderColor = if (habit.isCompletedToday) scheme.primary.copy(alpha = 0.4f) else scheme.outline,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Habit Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (habit.isCompletedToday) scheme.primary else scheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = habitIcon,
                    contentDescription = null,
                    tint = if (habit.isCompletedToday) scheme.onPrimary else scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val typeLabel = if (habit.type == HabitType.FOCUS) {
                        "${habit.durationMinutes} ${strings.minutesShort}"
                    } else {
                        "✓ Todo"
                    }
                    Text(
                        text = "$typeLabel • ⏰ ${habit.scheduledTime}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = scheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        text = " • 🔥 ${habit.streakDays} ${strings.habitStreak}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = scheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(Modifier.width(6.dp))

            // Focus button if FOCUS type
            if (habit.type == HabitType.FOCUS) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.primaryContainer)
                        .border(1.dp, scheme.primary.copy(alpha = 0.3f), CircleShape)
                        .softClickable(
                            onClick = onStartFocus,
                            shape = CircleShape,
                            pressedScale = 0.90f
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FocusIcons.Play,
                        contentDescription = strings.startHabitSession,
                        tint = scheme.primary,
                        modifier = Modifier
                            .size(16.dp)
                            .offset(x = 1.dp)
                    )
                }

                Spacer(Modifier.width(6.dp))
            }

            // Checkmark Toggle Button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (habit.isCompletedToday) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, if (habit.isCompletedToday) scheme.primary else scheme.outline, CircleShape)
                    .softClickable(
                        onClick = onToggleDone,
                        shape = CircleShape,
                        pressedScale = 0.90f
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Check,
                    contentDescription = strings.habitDone,
                    tint = if (habit.isCompletedToday) scheme.onPrimary else scheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(4.dp))

            // Delete Habit Button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .softClickable(
                        onClick = onDelete,
                        shape = CircleShape,
                        pressedScale = 0.88f
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Trash,
                    contentDescription = strings.deleteHabit,
                    tint = scheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
