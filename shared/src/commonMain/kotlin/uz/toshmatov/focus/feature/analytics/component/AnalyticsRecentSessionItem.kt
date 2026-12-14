package uz.toshmatov.focus.feature.analytics.component

import uz.toshmatov.focus.core.localization.localizedName
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.EnergyLevel
import uz.toshmatov.focus.domain.model.FocusSession

@Composable
fun AnalyticsRecentSessionItem(
    session: FocusSession,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = 14.dp,
        backgroundColor = scheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Timer,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.taskTitleSnapshot ?: session.preset.localizedName(strings),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )
                Text(
                    text = "${session.plannedDurationMs / 60_000L} ${strings.minutesShort} • ${strings.complete}",
                    style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
                )
            }

            if (session.energyAfter != null) {
                val energyIcon = when (session.energyAfter) {
                    EnergyLevel.LOW -> FocusIcons.EnergyLow
                    EnergyLevel.NORMAL -> FocusIcons.EnergyNormal
                    EnergyLevel.HIGH -> FocusIcons.EnergyHigh
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(scheme.primaryContainer.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = energyIcon,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
