package uz.toshmatov.focus.feature.dashboard.component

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun CustomTimePickerBottomSheet(
    currentMinutes: Int,
    onApply: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    var selectedMinutes by remember { mutableStateOf(currentMinutes) }

    val quickPresets = listOf(10, 15, 20, 25, 30, 45, 60, 90, 120)

    FocusBottomSheet(
        onDismiss = onDismiss,
        title = strings.pickDuration
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val hours = selectedMinutes / 60
            val mins = selectedMinutes % 60
            val formattedDisplay = if (hours > 0) {
                "$hours ${strings.hoursShort} ${mins.toString().padStart(2, '0')} ${strings.minutesShort}"
            } else {
                "$mins ${strings.minutesShort}"
            }

            // Large Display: "soat bo'lsa oxirida minut chiqishi kerak"
            Text(
                text = formattedDisplay,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary,
                    letterSpacing = (-0.5).sp
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Stepper: [-5 min] and [+5 min]
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(scheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(1.dp, scheme.outline, CircleShape)
                        .softClickable(
                            onClick = { selectedMinutes = (selectedMinutes - 5).coerceAtLeast(5) },
                            shape = CircleShape,
                            pressedScale = 0.90f
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "-5",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurfaceVariant
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(scheme.primaryContainer)
                        .border(1.dp, scheme.primary.copy(alpha = 0.4f), CircleShape)
                        .softClickable(
                            onClick = { selectedMinutes = (selectedMinutes + 5).coerceAtMost(180) },
                            shape = CircleShape,
                            pressedScale = 0.90f
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+5",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPresets.take(5).forEach { mins ->
                    val isSelected = selectedMinutes == mins
                    val chipShape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(if (isSelected) scheme.primary else scheme.surface)
                            .border(1.dp, if (isSelected) scheme.primary else scheme.outline, chipShape)
                            .softClickable(
                                onClick = { selectedMinutes = mins },
                                shape = chipShape,
                                pressedScale = 0.92f
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mins}m",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPresets.drop(5).forEach { mins ->
                    val isSelected = selectedMinutes == mins
                    val chipShape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(if (isSelected) scheme.primary else scheme.surface)
                            .border(1.dp, if (isSelected) scheme.primary else scheme.outline, chipShape)
                            .softClickable(
                                onClick = { selectedMinutes = mins },
                                shape = chipShape,
                                pressedScale = 0.92f
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mins}m",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) scheme.onPrimary else scheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            CalmPrimaryButton(
                text = strings.applyDuration,
                onClick = { onApply(selectedMinutes) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
