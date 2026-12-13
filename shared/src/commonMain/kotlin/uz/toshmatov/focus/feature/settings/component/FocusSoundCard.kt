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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.localization.rememberFocusSoundStrings
import uz.toshmatov.focus.domain.model.FocusSound

/** Picks the looping background sound of a focus session (off or one of four) and its volume. */
@Composable
fun FocusSoundCard(
    selectedSoundId: String,
    volume: Float,
    onSelectSound: (FocusSound) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = rememberFocusSoundStrings()
    val selected = FocusSound.fromId(selectedSoundId)

    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Column {
            Text(
                text = strings.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.description,
                style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
            )
            Spacer(Modifier.height(14.dp))

            FocusSound.entries.chunked(3).forEachIndexed { index, row ->
                if (index > 0) Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { sound ->
                        val isSelected = sound == selected
                        val shape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(shape)
                                .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.4f))
                                .border(1.dp, if (isSelected) scheme.primary else scheme.outline, shape)
                                .softClickable(onClick = { onSelectSound(sound) }, shape = shape, pressedScale = 0.92f)
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.nameOf(sound),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) scheme.onPrimary else scheme.onSurface
                                )
                            )
                        }
                    }
                    // Keep the last row's cells the same width as the full rows.
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }

            if (selected != FocusSound.OFF) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = strings.volume,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurfaceVariant
                )
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
