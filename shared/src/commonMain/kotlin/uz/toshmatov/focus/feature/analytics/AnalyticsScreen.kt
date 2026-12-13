package uz.toshmatov.focus.feature.analytics

import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.FocusTopBar
import uz.toshmatov.focus.core.design.components.FocusTopBarContentOffset
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.achievements
import uz.toshmatov.focus.core.localization.rememberCalendarStrings
import uz.toshmatov.focus.feature.analytics.component.AnalyticsDayDetailSheet
import uz.toshmatov.focus.feature.analytics.component.AnalyticsHabitCalendar
import uz.toshmatov.focus.feature.analytics.component.AnalyticsPeriodSummary
import uz.toshmatov.focus.domain.model.FocusStats
import uz.toshmatov.focus.feature.analytics.component.AnalyticsMetricCard
import uz.toshmatov.focus.feature.analytics.component.AnalyticsRecentSessionItem
import uz.toshmatov.focus.feature.analytics.component.AnalyticsWeeklyBarChart
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsIntent
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsUiState

@Composable
fun AnalyticsRoute(
    onOpenMahalla: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: AnalyticsViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()
    AnalyticsScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenMahalla = onOpenMahalla,
        onOpenAchievements = onOpenAchievements,
        modifier = modifier
    )
}

@Composable
fun AnalyticsScreen(
    state: AnalyticsUiState,
    onIntent: (AnalyticsIntent) -> Unit = {},
    onOpenMahalla: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val stats = state.stats
    val strings = LocalStrings.current
    val calendarStrings = rememberCalendarStrings()
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = topInset + FocusTopBarContentOffset, bottom = 135.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. Main Stat Metric Cards (Row 1)
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnalyticsMetricCard(
                    label = strings.todayFocus,
                    value = "${stats.todayFocusMinutes} ${strings.minutesShort}",
                    subtitle = strings.focusTimeTodayDesc,
                    valueColor = scheme.primary,
                    modifier = Modifier.weight(1f)
                )

                AnalyticsMetricCard(
                    label = strings.weeklyFocus,
                    value = "${stats.weeklyFocusMinutes} ${strings.minutesShort}",
                    subtitle = strings.totalThisWeekDesc,
                    valueColor = scheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Stat Metric Cards (Row 2)
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnalyticsMetricCard(
                    label = strings.totalSessions,
                    value = "${stats.completedSessionsCount}",
                    subtitle = strings.completedSessionsDesc,
                    valueColor = scheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                AnalyticsMetricCard(
                    label = strings.completionRate,
                    value = "${stats.taskCompletionRatePercent}%",
                    subtitle = strings.taskIntentionsMetDesc,
                    valueColor = scheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Entry to the mahalla (building history)
            FocusCard(contentPadding = 14.dp, onClick = onOpenMahalla) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.mahallaTitle,
                            style = FocusTextStyles.BuildingName.copy(
                                fontSize = 15.sp,
                                color = scheme.onSurface
                            )
                        )
                        Text(
                            text = strings.mahallaEntrySubtitle,
                            style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant)
                        )
                    }
                    Icon(
                        imageVector = FocusIcons.ChevronRight,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Entry to the achievements
            FocusCard(contentPadding = 14.dp, onClick = onOpenAchievements) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.achievements.screenTitle,
                            style = FocusTextStyles.BuildingName.copy(
                                fontSize = 15.sp,
                                color = scheme.onSurface
                            )
                        )
                        Text(
                            text = strings.achievements.entrySubtitle,
                            style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant)
                        )
                    }
                    Icon(
                        imageVector = FocusIcons.ChevronRight,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Weekly Distribution Bar Chart
            Text(
                text = strings.focusTrends.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            AnalyticsWeeklyBarChart(
                weeklyHistory = stats.weeklyHistory
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Habit calendar / heat map + week and month totals
            Text(
                text = calendarStrings.title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
            AnalyticsHabitCalendar(
                calendar = state.calendar,
                onPreviousMonth = { onIntent(AnalyticsIntent.PreviousMonth) },
                onNextMonth = { onIntent(AnalyticsIntent.NextMonth) },
                onDayClick = { onIntent(AnalyticsIntent.SelectDay(it)) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            AnalyticsPeriodSummary(
                weekSummary = state.calendar.weekSummary,
                monthSummary = state.calendar.monthSummary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Recent Completed Sessions History
            Text(
                text = strings.recentSessions.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            if (stats.recentSessions.isEmpty()) {
                FocusEmptyState(
                    icon = FocusIcons.EmptyBox,
                    title = strings.noStatsYet,
                    subtitle = strings.unlockHabitsDesc,
                    verticalPadding = 24.dp
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stats.recentSessions.take(5).forEach { session ->
                        AnalyticsRecentSessionItem(session = session)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        state.selectedDay
            ?.let { date -> state.calendar.days.firstOrNull { it.date == date } }
            ?.let { day -> AnalyticsDayDetailSheet(day = day, onDismiss = { onIntent(AnalyticsIntent.DismissDay) }) }

        // Translucent Pinned TopBar & Status Bar Layer
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to scheme.background,
                        0.80f to scheme.background.copy(alpha = 0.96f),
                        1f to scheme.background.copy(alpha = 0.85f)
                    )
                )
                .padding(top = topInset)
                .padding(vertical = 6.dp) // FocusTopBar owns its horizontal insets
        ) {
            FocusTopBar()
        }
    }
}
