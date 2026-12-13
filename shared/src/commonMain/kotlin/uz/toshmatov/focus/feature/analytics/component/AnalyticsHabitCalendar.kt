package uz.toshmatov.focus.feature.analytics.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.rememberCalendarStrings
import uz.toshmatov.focus.core.localization.weekdayShort
import uz.toshmatov.focus.domain.model.CalendarDay
import uz.toshmatov.focus.domain.model.MonthCalendar

private val LEVELS = 4

/** Heat colour of a day: empty days are a neutral tint, others step up in [LEVELS] intensities of the primary. */
@Composable
private fun heatColor(intensity: Float): Color {
    val scheme = MaterialTheme.colorScheme
    if (intensity <= 0f) return scheme.onSurface.copy(alpha = 0.05f).compositeOver(scheme.surface)
    val level = kotlin.math.ceil(intensity * LEVELS).toInt().coerceIn(1, LEVELS)
    return scheme.primary.copy(alpha = 0.18f + 0.82f * level / LEVELS).compositeOver(scheme.surface)
}

@Composable
fun AnalyticsHabitCalendar(
    calendar: MonthCalendar,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val cal = rememberCalendarStrings()

    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 16.dp, backgroundColor = scheme.surface) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonthArrow(FocusIcons.ChevronLeft, cal.previousMonth, enabled = true, onClick = onPreviousMonth)
            Text(
                text = cal.monthTitle(calendar.year, calendar.month),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            MonthArrow(FocusIcons.ChevronRight, cal.nextMonth, enabled = !calendar.isCurrentMonth, onClick = onNextMonth)
        }
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { day ->
                Text(
                    text = strings.weekdayShort(day),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        // Month grid: Monday-first rows of 7; leading blanks pad the first row, trailing blanks the last.
        val cells: List<CalendarDay?> = List(calendar.leadingBlankDays) { null } + calendar.days
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            cells.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 0 until 7) {
                        val day = week.getOrNull(i)
                        if (day == null) Spacer(Modifier.weight(1f).aspectRatio(1f))
                        else DayCell(day, onClick = { onDayClick(day.date) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.align(Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(cal.less, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
            listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach {
                Box(Modifier.size(12.dp).background(heatColor(it), RoundedCornerShape(3.dp)))
            }
            Text(cal.more, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MonthArrow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(40.dp)
            .softClickable(onClick = onClick, shape = CircleShape, enabled = enabled),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = scheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.3f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun DayCell(day: CalendarDay, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val fill = heatColor(day.intensity)
    val shape = RoundedCornerShape(8.dp)
    // Dark text on pale cells, onPrimary once the fill is strong enough.
    val textColor = if (day.intensity > 0.5f) scheme.onPrimary else scheme.onSurface
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .softClickable(onClick = onClick, shape = shape, enabled = !day.isFuture)
            .background(fill)
            .then(if (day.isToday) Modifier.border(1.5.dp, scheme.primary, shape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.date.day.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium
            ),
            color = textColor.copy(alpha = if (day.isFuture) 0.35f else 1f)
        )
    }
}
