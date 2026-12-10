package uz.toshmatov.focus.feature.settings.component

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun BreakDurationSelectorCard(
    breakDurationMinutes: Int,
    onSelectBreakDuration: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = 16.dp
    ) {
        Column {
            Text(
                text = strings.breakDuration,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.breakDurationDesc,
                style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
            )

            Spacer(modifier = Modifier.height(14.dp))

            val breakOptions = listOf(5, 10, 15).map { it to "$it ${strings.minutesShort}" }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                breakOptions.forEach { (mins, label) ->
                    val isSelected = breakDurationMinutes == mins
                    val shape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.4f))
                            .border(1.dp, if (isSelected) scheme.primary else scheme.outline, shape)
                            .softClickable(
                                onClick = { onSelectBreakDuration(mins) },
                                shape = shape,
                                pressedScale = 0.92f
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        )
                    }
                }
            }
        }
    }
}
