package uz.toshmatov.focus.feature.analytics.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.weekdayShort
import uz.toshmatov.focus.domain.model.DailyFocusRecord

@Composable
fun AnalyticsWeeklyBarChart(
    weeklyHistory: List<DailyFocusRecord>,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    val maxMinutes = (weeklyHistory.maxOfOrNull { it.totalFocusMinutes } ?: 60).coerceAtLeast(30)

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = 18.dp,
        backgroundColor = scheme.surface
    ) {
        Text(
            text = strings.last7DaysActivity,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            weeklyHistory.forEach { dayRecord ->
                val heightRatio = (dayRecord.totalFocusMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.08f, 1f)
                val isToday = dayRecord == weeklyHistory.lastOrNull()
                val barShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (dayRecord.totalFocusMinutes > 0) "${dayRecord.totalFocusMinutes}m" else "-",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            color = scheme.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height((100 * heightRatio).dp)
                            .clip(barShape)
                            .background(
                                if (isToday) scheme.primary
                                else if (dayRecord.totalFocusMinutes > 0) scheme.secondaryContainer
                                else scheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.weekdayShort(dayRecord.dayOfWeek),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (isToday) scheme.primary else scheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}
