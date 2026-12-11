package uz.toshmatov.focus.feature.tasks.component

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.FocusTextField
import uz.toshmatov.focus.core.design.components.TimeChipRow
import uz.toshmatov.focus.core.design.components.TimeWheelPicker
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.components.FocusBottomSheetDefaults
import uz.toshmatov.focus.domain.model.ReminderRepeat
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun CreateTaskBottomSheet(
    title: String,
    onTitleChange: (String) -> Unit,
    durationMinutes: Int,
    onDurationChange: (Int) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    reminderEnabled: Boolean,
    onReminderEnabledChange: (Boolean) -> Unit,
    reminderTime: String,
    onReminderTimeChange: (String) -> Unit,
    reminderRepeat: ReminderRepeat,
    onReminderRepeatChange: (ReminderRepeat) -> Unit,
    reminderDays: List<Int>,
    onReminderDayToggle: (Int) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    isEditing: Boolean = false
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    FocusBottomSheet(
        onDismiss = onDismiss,
        title = if (isEditing) strings.editTask else strings.newTask
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(
                text = strings.taskTitleAndIntention,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = scheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(8.dp))

            FocusTextField(
                value = title,
                onValueChange = onTitleChange,
                placeholder = strings.taskNamePlaceholder,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = strings.taskDuration,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = scheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(15, 25, 45, 60).forEach { mins ->
                    val isSelected = durationMinutes == mins
                    val pillShape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(pillShape)
                            .background(
                                if (isSelected) scheme.primaryContainer
                                else scheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) scheme.primary else scheme.outline.copy(alpha = 0.3f),
                                shape = pillShape
                            )
                            .softClickable(
                                onClick = { onDurationChange(mins) },
                                shape = pillShape,
                                pressedScale = 0.94f
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mins} ${strings.minutesShort}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = strings.notesOptional,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = scheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(8.dp))

            FocusTextField(
                value = note,
                onValueChange = onNoteChange,
                placeholder = strings.notesPlaceholder,
                singleLine = false,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            // Optional reminder: same time chips as habits, plus repeat (once / daily / chosen weekdays).
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = strings.reminderSectionTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = scheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = reminderEnabled, onCheckedChange = onReminderEnabledChange)
            }
            if (reminderEnabled) {
                Spacer(Modifier.height(8.dp))
                TimeChipRow(
                    selected = reminderTime,
                    onSelect = onReminderTimeChange,
                    edgePadding = FocusBottomSheetDefaults.HorizontalPadding
                )
                Spacer(Modifier.height(8.dp))
                TimeWheelPicker(time = reminderTime, onTimeChange = onReminderTimeChange)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = strings.reminderRepeatLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = scheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ReminderRepeat.ONCE to strings.reminderOnce,
                        ReminderRepeat.DAILY to strings.reminderDaily,
                        ReminderRepeat.WEEKLY to strings.reminderWeekly
                    ).forEach { (repeat, label) ->
                        SelectChip(
                            label = label,
                            selected = reminderRepeat == repeat,
                            onClick = { onReminderRepeatChange(repeat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (reminderRepeat == ReminderRepeat.WEEKLY) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        strings.weekdayShortNames.forEachIndexed { i, name ->
                            SelectChip(
                                label = name,
                                selected = (i + 1) in reminderDays,
                                onClick = { onReminderDayToggle(i + 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            CalmPrimaryButton(
                text = strings.saveTask,
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SelectChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) scheme.primaryContainer else scheme.surfaceVariant.copy(alpha = 0.4f))
            .border(1.dp, if (selected) scheme.primary else scheme.outline.copy(alpha = 0.3f), shape)
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.94f)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            maxLines = 1,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
            )
        )
    }
}
