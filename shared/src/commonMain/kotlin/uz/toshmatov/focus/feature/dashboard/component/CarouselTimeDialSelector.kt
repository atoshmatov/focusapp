package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun CarouselTimeDialSelector(
    totalMinutes: Int,
    onDurationChange: (Int) -> Unit,
    isEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    val durationText = if (hours > 0) {
        "$hours ${strings.hoursShort} ${minutes.toString().padStart(2, '0')} ${strings.minutesShort}"
    } else {
        "$minutes ${strings.minutesShort}"
    }

    val pillShape = RoundedCornerShape(12.dp)

    FocusCard(
        modifier = modifier
            .fillMaxWidth()
            .then(if (!isEnabled) Modifier.alpha(0.6f) else Modifier),
        backgroundColor = scheme.surface,
        borderColor = scheme.outline,
        contentPadding = 16.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header: Title and Glowing Formatted Time Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = FocusIcons.Timer,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.taskDuration.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = scheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                    )
                }

                // Glowing Time Badge ("soat bo'lsa oxirida minut chiqishi kerak")
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(scheme.primaryContainer)
                        .border(1.dp, scheme.primary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = durationText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Carousel Level 1: SOAT (Hours Roller)
            Text(
                text = strings.hoursShort.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant.copy(alpha = 0.75f),
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                )
            )
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val hourOptions = listOf(0, 1, 2, 3, 4)
                hourOptions.forEach { h ->
                    val isSelected = hours == h
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .width(60.dp)
                            .clip(pillShape)
                            .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.35f))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) scheme.primary else scheme.outline.copy(alpha = 0.5f),
                                shape = pillShape
                            )
                            .then(
                                if (isEnabled) {
                                    Modifier.softClickable(
                                        onClick = {
                                            val newMins = if (h == 0 && minutes == 0) 25 else minutes
                                            onDurationChange(h * 60 + newMins)
                                        },
                                        shape = pillShape,
                                        pressedScale = 0.92f
                                    )
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${h}s",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Carousel Level 2: DAQIQA (Minutes Roller)
            Text(
                text = strings.minutesShort.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant.copy(alpha = 0.75f),
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                )
            )
            Spacer(Modifier.height(6.dp))

            val minuteOptions = if (hours == 0) {
                listOf(10, 15, 20, 25, 30, 45, 50)
            } else {
                listOf(0, 10, 15, 20, 30, 45)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                minuteOptions.forEach { m ->
                    val isSelected = minutes == m
                    val displayLabel = if (m == 0) "00m" else "${m}m"
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .width(58.dp)
                            .clip(pillShape)
                            .background(if (isSelected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.35f))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) scheme.primary else scheme.outline.copy(alpha = 0.5f),
                                shape = pillShape
                            )
                            .then(
                                if (isEnabled) {
                                    Modifier.softClickable(
                                        onClick = {
                                            val newTotal = hours * 60 + m
                                            onDurationChange(newTotal.coerceAtLeast(5))
                                        },
                                        shape = pillShape,
                                        pressedScale = 0.92f
                                    )
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayLabel,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Level 3: Tactile Fine-Tuning Steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val stepperShape = RoundedCornerShape(10.dp)
                val adjustments = listOf(
                    "-5m" to -5,
                    "+5m" to 5,
                    "+15m" to 15,
                    "+30m" to 30
                )

                adjustments.forEach { (label, delta) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .clip(stepperShape)
                            .background(scheme.surfaceVariant.copy(alpha = 0.3f))
                            .border(1.dp, scheme.outline.copy(alpha = 0.4f), stepperShape)
                            .then(
                                if (isEnabled) {
                                    Modifier.softClickable(
                                        onClick = {
                                            val target = (totalMinutes + delta).coerceIn(5, 240)
                                            onDurationChange(target)
                                        },
                                        shape = stepperShape,
                                        pressedScale = 0.90f
                                    )
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = scheme.primary,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
