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
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.rememberCalendarStrings
import uz.toshmatov.focus.domain.model.PeriodSummary

/** Week (last 7 days) and month totals: total focus, best streak, daily average. */
@Composable
fun AnalyticsPeriodSummary(
    weekSummary: PeriodSummary,
    monthSummary: PeriodSummary,
    modifier: Modifier = Modifier
) {
    val cal = rememberCalendarStrings()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SummaryCard(cal.weekSummary, weekSummary)
        SummaryCard(cal.monthSummary, monthSummary)
    }
}

@Composable
private fun SummaryCard(title: String, summary: PeriodSummary) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val cal = rememberCalendarStrings()
    FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp, backgroundColor = scheme.surface) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = scheme.onSurface
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryValue(cal.totalFocus, "${summary.totalFocusMinutes} ${strings.minutesShort}", Modifier.weight(1f))
            SummaryValue(cal.bestStreak, "${summary.bestStreakDays} ${cal.daysShort}", Modifier.weight(1f))
            SummaryValue(cal.averagePerDay, "${summary.averageFocusMinutesPerDay} ${strings.minutesShort}", Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryValue(label: String, value: String, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = scheme.primary
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}
