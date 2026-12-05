package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.FocusTextField
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.HabitType

@Composable
fun AddHabitBottomSheet(
    onSave: (title: String, type: HabitType, durationMinutes: Int, scheduledTime: String, iconType: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    var title by remember { mutableStateOf("") }
    var habitType by remember { mutableStateOf(HabitType.FOCUS) }
    var durationMinutes by remember { mutableStateOf(20) }
    var scheduledTime by remember { mutableStateOf("09:00") }
    var selectedIcon by remember { mutableStateOf("book") }

    val iconOptions = listOf(
        "book" to FocusIcons.Book,
        "code" to FocusIcons.Code,
        "globe" to FocusIcons.Globe,
        "heart" to FocusIcons.Heart,
        "sparkle" to FocusIcons.Sparkle
    )

    val timeOptions = listOf("07:00", "08:30", "09:00", "14:00", "18:00", "20:00", "21:30")
    val durationOptions = listOf(15, 20, 25, 30, 45)

    FocusBottomSheet(
        onDismiss = onDismiss,
        title = strings.addHabit
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FocusTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = strings.habitTitlePlaceholder,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // Habit Type Selector (FOCUS vs TODO)
            Text(
                text = strings.habitType.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Focus Option
                val isFocus = habitType == HabitType.FOCUS
                val chipShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(chipShape)
                        .background(if (isFocus) scheme.primaryContainer else scheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(1.dp, if (isFocus) scheme.primary else scheme.outline, chipShape)
                        .softClickable(
                            onClick = { habitType = HabitType.FOCUS },
                            shape = chipShape,
                            pressedScale = 0.94f
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⏱ ${strings.habitFocusType}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isFocus) scheme.primary else scheme.onSurface
                        )
                    )
                }

                // Todo Option
                val isTodo = habitType == HabitType.TODO
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(chipShape)
                        .background(if (isTodo) scheme.primaryContainer else scheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(1.dp, if (isTodo) scheme.primary else scheme.outline, chipShape)
                        .softClickable(
                            onClick = { habitType = HabitType.TODO },
                            shape = chipShape,
                            pressedScale = 0.94f
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓ ${strings.habitTodoType}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isTodo) scheme.primary else scheme.onSurface
                        )
                    )
                }
            }

            if (habitType == HabitType.FOCUS) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.taskDuration.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    durationOptions.forEach { d ->
                        val isSelected = durationMinutes == d
                        val shape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(shape)
                                .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.35f))
                                .border(1.dp, if (isSelected) scheme.primary else scheme.outline, shape)
                                .softClickable(
                                    onClick = { durationMinutes = d },
                                    shape = shape,
                                    pressedScale = 0.92f
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${d}m",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) scheme.onPrimary else scheme.onSurface
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Scheduled Time Row
            Text(
                text = "${strings.scheduledTime.uppercase()} (${strings.scheduledTimeDesc})",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant,
                    letterSpacing = 0.8.sp
                )
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timeOptions.forEach { t ->
                    val isSelected = scheduledTime == t
                    val shape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(shape)
                            .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.35f))
                            .border(1.dp, if (isSelected) scheme.primary else scheme.outline, shape)
                            .softClickable(
                                onClick = { scheduledTime = t },
                                shape = shape,
                                pressedScale = 0.92f
                            )
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = t,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Icon Options
            Text(
                text = "IKONKA",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                iconOptions.forEach { (type, icon) ->
                    val isSelected = selectedIcon == type
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.35f))
                            .border(1.dp, if (isSelected) scheme.primary else scheme.outline, CircleShape)
                            .softClickable(
                                onClick = { selectedIcon = type },
                                shape = CircleShape,
                                pressedScale = 0.90f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) scheme.onPrimary else scheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            CalmPrimaryButton(
                text = strings.saveHabit,
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, habitType, durationMinutes, scheduledTime, selectedIcon)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
