package uz.toshmatov.focus.feature.analytics.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.rememberCalendarStrings
import uz.toshmatov.focus.domain.model.CalendarDay

@Composable
fun AnalyticsDayDetailSheet(day: CalendarDay, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val cal = rememberCalendarStrings()

    FocusBottomSheet(
        onDismiss = onDismiss,
        title = cal.dayTitle(day.date.year, day.date.month.ordinal + 1, day.date.day)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(cal.focusTime, "${day.focusMinutes} ${strings.minutesShort}", Modifier.weight(1f))
            StatTile(cal.pomodoros, day.pomodoroCount.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = cal.habitsDone,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = scheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        if (day.completedHabitTitles.isEmpty()) {
            Text(
                text = if (day.isEmpty) cal.noActivity else cal.noHabitsDone,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                day.completedHabitTitles.forEach {
                    Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    FocusCard(modifier = modifier, contentPadding = 14.dp, backgroundColor = scheme.surface) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = scheme.primary
        )
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
    }
}
