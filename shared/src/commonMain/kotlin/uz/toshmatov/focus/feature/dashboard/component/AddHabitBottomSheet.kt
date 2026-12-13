package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import uz.toshmatov.focus.core.localization.getHabitIconStrings
import uz.toshmatov.focus.core.localization.getHabitFlowStrings
import uz.toshmatov.focus.core.localization.LocalLanguageSelection
import uz.toshmatov.focus.core.design.components.HabitIconPicker
import uz.toshmatov.focus.core.design.components.FocusBottomSheetDefaults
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
import uz.toshmatov.focus.core.design.components.CalmSecondaryButton
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.FocusTextField
import uz.toshmatov.focus.core.design.components.TimeChipRow
import uz.toshmatov.focus.core.design.components.TimeWheelPicker
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.HabitType
import uz.toshmatov.focus.core.localization.rememberCardActionStrings

@Composable
fun AddHabitBottomSheet(
    /** Non-null = edit mode: the form starts from this habit and saving updates it. */
    initial: HabitItem? = null,
    onSave: (title: String, type: HabitType, durationMinutes: Int, scheduledTime: String, iconType: String, startNow: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    val isEditing = initial != null
    val cardStrings = rememberCardActionStrings()
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var habitType by remember { mutableStateOf(initial?.type ?: HabitType.FOCUS) }
    var durationMinutes by remember { mutableStateOf(initial?.durationMinutes ?: 20) }
    var scheduledTime by remember { mutableStateOf(initial?.scheduledTime ?: "09:00") }
    var selectedIcon by remember { mutableStateOf(initial?.iconType ?: "book") }

    val language = LocalLanguageSelection.current
    val iconStrings = remember(language) { getHabitIconStrings(language.language, language.uzbekNewAlphabet) }

    val flowStrings = remember(language) { getHabitFlowStrings(language.language, language.uzbekNewAlphabet) }

    val durationOptions = listOf(15, 20, 25, 30, 45)

    FocusBottomSheet(
        onDismiss = onDismiss,
        title = if (isEditing) cardStrings.editHabit else strings.addHabit,
        footer = {
            val canSave = title.isNotBlank()
            if (habitType == HabitType.FOCUS && !isEditing) {
                CalmPrimaryButton(
                    text = flowStrings.saveAndStart,
                    icon = FocusIcons.Play,
                    enabled = canSave,
                    onClick = { onSave(title, habitType, durationMinutes, scheduledTime, selectedIcon, true) },
                    modifier = Modifier.fillMaxWidth()
                )
                CalmSecondaryButton(
                    text = strings.saveHabit,
                    enabled = canSave,
                    onClick = { onSave(title, habitType, durationMinutes, scheduledTime, selectedIcon, false) },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                CalmPrimaryButton(
                    text = strings.saveHabit,
                    enabled = canSave,
                    onClick = { onSave(title, habitType, durationMinutes, scheduledTime, selectedIcon, false) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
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
                    TypeLabel(FocusIcons.Timer, strings.habitFocusType, if (isFocus) scheme.primary else scheme.onSurface)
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
                    TypeLabel(FocusIcons.Check, strings.habitTodoType, if (isTodo) scheme.primary else scheme.onSurface)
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
            TimeChipRow(
                selected = scheduledTime,
                onSelect = { scheduledTime = it },
                edgePadding = FocusBottomSheetDefaults.HorizontalPadding
            )
            Spacer(Modifier.height(4.dp))
            TimeWheelPicker(time = scheduledTime, onTimeChange = { scheduledTime = it })

            Spacer(Modifier.height(16.dp))

            // Icon picker: categories + grid (60+ icons), selection ring.
            Text(
                text = iconStrings.sectionTitle.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            )
            Spacer(Modifier.height(8.dp))
            HabitIconPicker(
                selectedId = selectedIcon,
                onSelect = { selectedIcon = it },
                strings = iconStrings,
                edgePadding = FocusBottomSheetDefaults.HorizontalPadding
            )

        }
    }
}

@Composable
private fun TypeLabel(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
    }
}
