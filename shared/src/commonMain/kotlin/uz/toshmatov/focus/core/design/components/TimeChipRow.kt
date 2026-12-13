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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Default "HH:mm" choices for reminders (habits and tasks share them). */
val ReminderTimeOptions = listOf("07:00", "08:30", "09:00", "14:00", "18:00", "20:00", "21:30")

/** Horizontal row of selectable time chips; the one time picker for habit and task reminders. */
@Composable
fun TimeChipRow(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    options: List<String> = ReminderTimeOptions,
    /**
     * The parent's horizontal padding. The row bleeds through it and re-applies it as *inner* padding,
     * so chips scroll to the very edge (soft fade) instead of being cut at the padding line.
     */
    edgePadding: Dp = 0.dp
) {
    val scheme = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .bleedHorizontally(edgePadding)
            .horizontalEdgeFade(scroll)
            .horizontalScroll(scroll)
            .padding(horizontal = edgePadding, vertical = 2.dp),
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
