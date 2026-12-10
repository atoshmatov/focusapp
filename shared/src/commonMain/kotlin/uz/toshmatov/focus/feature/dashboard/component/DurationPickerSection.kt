package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.DurationRuler
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.FocusPreset

private val QuickPresets = listOf(
    FocusPreset.QUICK_FOCUS,
    FocusPreset.CLASSIC_POMODORO,
    FocusPreset.DEEP_WORK,
    FocusPreset.LONG_FOCUS
)

/**
 * Dashboard duration picker: big "25 min" readout, ruler, quick preset chips.
 * While a session is running/paused the ruler is replaced by the countdown readout.
 */
@Composable
fun DurationPickerSection(
    plannedMinutes: Int,
    remainingMs: Long,
    isEditable: Boolean,
    hapticsEnabled: Boolean,
    onMinutesChange: (Int) -> Unit,
    onPresetSelect: (FocusPreset) -> Unit,
    onCustomClick: () -> Unit,
    onTimerClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isEditable) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = plannedMinutes.toString(),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onBackground,
                        fontFeatureSettings = "tnum"
                    ),
                    modifier = Modifier.alignByBaseline()
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.minutesShort,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurfaceVariant
                    ),
                    modifier = Modifier.alignByBaseline()
                )
            }

            Spacer(Modifier.height(8.dp))

            DurationRuler(
                minutes = plannedMinutes,
                onMinutesChange = onMinutesChange,
                hapticsEnabled = hapticsEnabled
            )

            Spacer(Modifier.height(12.dp))

            val matchesPreset = QuickPresets.any { it.defaultMinutes == plannedMinutes }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickPresets.forEach { preset ->
                    DurationChip(
                        label = preset.defaultMinutes.toString(),
                        description = "${preset.defaultMinutes} ${strings.minutesShort}",
                        selected = preset.defaultMinutes == plannedMinutes,
                        onClick = { onPresetSelect(preset) },
                        modifier = Modifier.weight(1f)
                    )
                }
                DurationChip(
                    label = strings.customDuration,
                    description = strings.customDuration,
                    selected = !matchesPreset,
                    onClick = onCustomClick,
                    modifier = Modifier.weight(1.4f)
                )
            }
        } else {
            val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
            val hours = totalSeconds / 3600
            val mins = (totalSeconds % 3600) / 60
            val secs = totalSeconds % 60
            val text = if (hours > 0) {
                "$hours:${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
            } else {
                "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
            }
            Text(
                text = text,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onBackground,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onTimerClick)
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            )
        }
    }
}

@Composable
private fun DurationChip(
    label: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val isDark = scheme.background.luminance() < 0.5f
    val idleBorder = if (isDark) scheme.onSurfaceVariant.copy(alpha = 0.5f) else scheme.outline

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (selected) scheme.primaryContainer else scheme.surface)
            .border(1.dp, if (selected) scheme.secondary else idleBorder, shape)
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.96f)
            .semantics {
                contentDescription = description
                this.selected = selected
            }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            maxLines = 1,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = scheme.onSurface,
                fontFeatureSettings = "tnum"
            )
        )
    }
}
