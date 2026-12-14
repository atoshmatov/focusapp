package uz.toshmatov.focus.feature.dashboard.component

import uz.toshmatov.focus.core.localization.localizedName
import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.MahallaBuilding
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.icon.icon
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.rememberStreakShieldStrings
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.domain.model.EnergyLevel
import uz.toshmatov.focus.domain.model.FocusPreset

/** Compact daily goal ring + streak. Informational only, so Start stays the primary action. */
@Composable
fun DailyGoalStreakCard(
    todayMinutes: Int,
    goalMinutes: Int,
    streakDays: Int,
    modifier: Modifier = Modifier,
    /** Streak shields in the bank; shown as a small shield badge next to the streak. */
    shieldCount: Int = 0,
    reduceMotion: Boolean = false,
    /** Planned session length; picks which mahalla building the card shows. */
    plannedMinutes: Int = 25,
    /** Opens the mahalla (building history) screen. */
    onClick: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val progress = if (goalMinutes > 0) (todayMinutes.toFloat() / goalMinutes).coerceIn(0f, 1f) else 0f
    val summary = "$todayMinutes / $goalMinutes ${strings.minutesShort}"
    val shieldTexts = rememberStreakShieldStrings()

    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 12.dp, onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    contentDescription = "${strings.dailyGoalLabel}: $summary. $streakDays ${strings.streakLabel}. ${shieldTexts.badgeDescription(shieldCount)}"
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The building (picked by the planned length) builds up with today's progress toward the daily goal (static, no entrance).
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(scheme.primaryContainer)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                MahallaBuilding(
                    type = BuildingType.forMinutes(plannedMinutes),
                    progress = progress,
                    modifier = Modifier.height(56.dp),
                    animateEntrance = false,
                    reduceMotion = reduceMotion
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.dailyGoalLabel,
                    style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant)
                )
                Text(
                    text = summary,
                    style = FocusTextStyles.Stat.copy(
                        fontSize = 17.sp,
                        color = scheme.onSurface
                    )
                )
            }
            Row(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.secondaryContainer.copy(alpha = if (shieldCount > 0) 1f else 0.5f))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = FocusIcons.ShieldFilled,
                    contentDescription = null,
                    tint = scheme.onSecondaryContainer.copy(alpha = if (shieldCount > 0) 1f else 0.6f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = shieldCount.toString(),
                    style = FocusTextStyles.Stat.copy(fontSize = 15.sp, color = scheme.onSecondaryContainer),
                    maxLines = 1
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.primaryContainer)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = FocusIcons.Flame,
                    contentDescription = null,
                    tint = scheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = streakDays.toString(),
                        style = FocusTextStyles.Stat.copy(
                            fontSize = 17.sp,
                            color = scheme.onPrimaryContainer
                        )
                    )
                    Text(
                        text = strings.streakLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = scheme.onPrimaryContainer,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

/** One-line preset suggestion based on the latest energy check-in. Tap selects the preset. */
@Composable
fun EnergyPresetChip(
    energy: EnergyLevel,
    selectedPreset: FocusPreset,
    onSelect: (FocusPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val preset = energy.suggestedPreset
    val isSelected = selectedPreset == preset
    val prefix = when (energy) {
        EnergyLevel.LOW -> strings.energySuggestLow
        EnergyLevel.NORMAL -> strings.energySuggestNormal
        EnergyLevel.HIGH -> strings.energySuggestHigh
    }
    val shape = RoundedCornerShape(24.dp)
    val isDark = scheme.background.luminance() < 0.5f
    val idleBorder = if (isDark) scheme.onSurfaceVariant.copy(alpha = 0.5f) else scheme.outline

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (isSelected) scheme.primaryContainer else scheme.surface)
            .border(1.dp, if (isSelected) scheme.secondary else idleBorder, shape)
            .softClickable(onClick = { onSelect(preset) }, shape = shape, pressedScale = 0.96f)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSelected) FocusIcons.Check else energy.icon,
            contentDescription = null,
            tint = scheme.onSurface,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$prefix · ${preset.localizedName(strings)} ${preset.defaultMinutes} ${strings.minutesShort}",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface
            )
        )
    }
}
