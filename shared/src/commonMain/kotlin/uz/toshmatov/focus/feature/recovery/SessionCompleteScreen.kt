package uz.toshmatov.focus.feature.recovery

import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.CalmSecondaryButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.MahallaBuilding
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.icon.icon
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.buildingDescription
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.domain.model.EnergyLevel
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionStatus

@Composable
fun SessionCompleteScreen(
    session: FocusSession?,
    onSaveEnergyAndFinish: (EnergyLevel?) -> Unit,
    onStartBreak: () -> Unit
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    var selectedEnergy by remember { mutableStateOf<EnergyLevel?>(null) }
    // Focused time vs. plan drives how far the teahouse gets built; a cut-short session
    // simply leaves the construction paused, never torn down.
    val focusedMs = session?.let {
        if (it.status == SessionStatus.ENDED_EARLY) {
            val end = it.endedAtUtc ?: (it.startedAtUtc + it.plannedDurationMs)
            ((end - it.startedAtUtc) - it.accumulatedPausedMs).coerceAtLeast(0L)
        } else it.plannedDurationMs
    }
    val durationMinutes = focusedMs?.let { (it / 60_000L).toInt() } ?: 25
    val buildProgress = session?.let {
        if (it.status != SessionStatus.ENDED_EARLY || it.plannedDurationMs <= 0L) 1f
        else (focusedMs!!.toFloat() / it.plannedDurationMs).coerceIn(0f, 0.98f)
    } ?: 1f
    val endedEarly = session?.status == SessionStatus.ENDED_EARLY
    val buildingType = BuildingType.forMinutes(((session?.plannedDurationMs ?: 25 * 60_000L) / 60_000L).toInt())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Center Trophy / Checkmark
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(width = 230.dp, height = 196.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(scheme.primaryContainer)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                MahallaBuilding(
                    type = buildingType,
                    progress = buildProgress,
                    contentDescription = strings.buildingDescription(buildingType)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (endedEarly) strings.teaHousePausedTitle else strings.sessionCompleteTitle,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onBackground
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (endedEarly) strings.teaHousePausedBody
                else strings.sessionCompleteBody.replace("{min}", durationMinutes.toString()),
                style = (if (endedEarly) FocusTextStyles.ComfortMessage else MaterialTheme.typography.bodyLarge)
                    .copy(color = scheme.onSurfaceVariant, fontSize = 17.sp),
                textAlign = TextAlign.Center
            )

            val taskSnapshot = session?.taskTitleSnapshot
            if (!taskSnapshot.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                val taskPillShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .clip(taskPillShape)
                        .background(scheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${strings.taskPrefix}$taskSnapshot",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                    )
                }
            }
        }

        // Energy Check-in section (Optional, calm)
        FocusCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 18.dp,
            backgroundColor = scheme.surface
        ) {
            Text(
                text = strings.energyCheckIn,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnergyLevel.entries.forEach { level ->
                    val isSelected = selectedEnergy == level
                    val chipShape = RoundedCornerShape(16.dp)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(
                                if (isSelected) scheme.primaryContainer
                                else scheme.surfaceVariant.copy(alpha = 0.35f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) scheme.primary else scheme.outline.copy(alpha = 0.3f),
                                shape = chipShape
                            )
                            .softClickable(
                                onClick = { selectedEnergy = level },
                                shape = chipShape,
                                pressedScale = 0.94f
                            )
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = level.icon,
                                contentDescription = null,
                                tint = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when (level) {
                                    EnergyLevel.LOW -> strings.energyLowLabel
                                    EnergyLevel.NORMAL -> strings.energyNormalLabel
                                    EnergyLevel.HIGH -> strings.energyHighLabel
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }

        // Actions
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CalmPrimaryButton(
                text = strings.doneBackHome,
                onClick = { onSaveEnergyAndFinish(selectedEnergy) },
                icon = FocusIcons.Check,
                modifier = Modifier.fillMaxWidth()
            )

            CalmSecondaryButton(
                text = strings.startCalmBreak,
                onClick = onStartBreak,
                icon = FocusIcons.Timer,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
