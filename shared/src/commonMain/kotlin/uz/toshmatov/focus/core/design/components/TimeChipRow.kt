package uz.toshmatov.focus.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Default "HH:mm" choices for reminders (habits and tasks share them). */
val ReminderTimeOptions = listOf("07:00", "08:30", "09:00", "14:00", "18:00", "20:00", "21:30")

/** Horizontal row of selectable time chips; the one time picker for habit and task reminders. */
@Composable
fun TimeChipRow(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    options: List<String> = ReminderTimeOptions
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { t ->
            val isSelected = selected == t
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(shape)
                    .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.35f))
                    .border(1.dp, if (isSelected) scheme.primary else scheme.outline, shape)
                    .softClickable(onClick = { onSelect(t) }, shape = shape, pressedScale = 0.92f)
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
}

/** Fine adjustment for a "HH:mm" value: -60 / -5 / +5 / +60 minutes (wraps around midnight). */
@Composable
fun TimeStepperRow(
    time: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val parts = time.split(":")
    val total = (parts.getOrNull(0)?.toIntOrNull() ?: 9) * 60 + (parts.getOrNull(1)?.toIntOrNull() ?: 0)
    fun shifted(delta: Int): String {
        val t = ((total + delta) % 1440 + 1440) % 1440
        return "${(t / 60).toString().padStart(2, '0')}:${(t % 60).toString().padStart(2, '0')}"
    }
    @Composable
    fun Step(label: String, delta: Int) {
        val shape = RoundedCornerShape(10.dp)
        Box(
            modifier = Modifier
                .height(36.dp)
                .clip(shape)
                .background(scheme.surfaceVariant.copy(alpha = 0.35f))
                .border(1.dp, scheme.outline, shape)
                .softClickable(onClick = { onChange(shifted(delta)) }, shape = shape, pressedScale = 0.92f)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurface))
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Step("−60", -60)
        Step("−5", -5)
        Text(
            text = time,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = scheme.primary),
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Step("+5", 5)
        Step("+60", 60)
    }
}
