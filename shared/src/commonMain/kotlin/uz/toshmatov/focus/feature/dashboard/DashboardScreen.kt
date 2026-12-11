package uz.toshmatov.focus.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.FocusTopBar
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.navigation.Screen
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.feature.dashboard.component.AddHabitBottomSheet
import uz.toshmatov.focus.feature.dashboard.component.DurationPickerSection
import uz.toshmatov.focus.feature.dashboard.component.CustomTimePickerBottomSheet
import uz.toshmatov.focus.feature.dashboard.component.DashboardControlsRow
import uz.toshmatov.focus.feature.dashboard.component.DailyGoalStreakCard
import uz.toshmatov.focus.feature.dashboard.component.DashboardTaskCard
import uz.toshmatov.focus.feature.dashboard.component.EnergyPresetChip
import uz.toshmatov.focus.feature.dashboard.component.HabitCardItem
import uz.toshmatov.focus.feature.dashboard.component.TaskSelectionBottomSheet
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardEffect
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardIntent
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardUiState
import uz.toshmatov.focus.core.localization.rememberNotificationUiStrings
import uz.toshmatov.focus.feature.notifications.inbox.rememberInboxFeed

@Composable
fun DashboardRoute(
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: DashboardViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is DashboardEffect.NavigateTo -> onNavigate(effect.route)
            }
        }
    }

    // Unread dot on the bell: same derived inbox the notification center shows.
    val inbox = rememberInboxFeed(rememberNotificationUiStrings())

    DashboardScreen(
        state = state,
        onIntent = viewModel::onIntent,
        hasUnreadNotifications = inbox.unreadCount > 0,
        onNotificationClick = { onNavigate(Screen.NotificationCenter.route) },
        onMahallaClick = { onNavigate(Screen.Mahalla.route) },
        modifier = modifier
    )
}

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onIntent: (DashboardIntent) -> Unit,
    onNotificationClick: () -> Unit = {},
    onMahallaClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    hasUnreadNotifications: Boolean = false
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val activeSession = state.activeSession
    val selectedPreset = state.selectedPreset
    val currentTask = state.currentTask

    val plannedMinutes = when {
        activeSession != null -> (activeSession.plannedDurationMs / (60 * 1000L)).toInt()
        selectedPreset == FocusPreset.CUSTOM -> state.customMinutes
        else -> selectedPreset.defaultMinutes
    }

    val currentStatus = activeSession?.status ?: SessionStatus.READY
    val isRunning = currentStatus == SessionStatus.RUNNING
    val isPausable = activeSession != null && activeSession.status != SessionStatus.READY

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        // 1. Scrollable Content (Passes gracefully under pinned TopBar)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = topInset + 54.dp, bottom = 135.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Goal + tea house header: compact, informational; Start stays the hero below.
            DailyGoalStreakCard(
                todayMinutes = state.todayFocusMinutes,
                goalMinutes = state.dailyGoalMinutes,
                streakDays = state.streakDays,
                plannedMinutes = plannedMinutes,
                onClick = onMahallaClick
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Duration picker: big readout + ruler + quick chips (countdown while a session is active)
            DurationPickerSection(
                plannedMinutes = plannedMinutes,
                remainingMs = state.remainingMs,
                isEditable = currentStatus == SessionStatus.READY,
                hapticsEnabled = state.hapticsEnabled,
                onMinutesChange = { mins ->
                    val preset = FocusPreset.entries.firstOrNull {
                        it != FocusPreset.CUSTOM && it.defaultMinutes == mins
                    }
                    if (preset != null) {
                        onIntent(DashboardIntent.SelectPreset(preset))
                    } else {
                        onIntent(DashboardIntent.SetCustomDuration(mins))
                    }
                },
                onPresetSelect = { onIntent(DashboardIntent.SelectPreset(it)) },
                onCustomClick = { onIntent(DashboardIntent.OpenCustomTimeSheet) },
                onTimerClick = { onIntent(DashboardIntent.NavigateToActiveTimer) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Timer Control Bar: Reset | Play/Pause | Skip
            DashboardControlsRow(
                isRunning = isRunning,
                isPausable = isPausable,
                onToggleTimer = { onIntent(DashboardIntent.ToggleTimer) },
                onResetTimer = { onIntent(DashboardIntent.ResetTimer) },
                onCompleteSession = { onIntent(DashboardIntent.CompleteSession) }
            )

            val suggestedEnergy = state.energyToday
            if (suggestedEnergy != null && activeSession == null) {
                Spacer(modifier = Modifier.height(12.dp))
                EnergyPresetChip(
                    energy = suggestedEnergy,
                    selectedPreset = selectedPreset,
                    onSelect = { onIntent(DashboardIntent.SelectPreset(it)) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Active Task Card (Directly linked with timer)
            DashboardTaskCard(
                currentTask = currentTask,
                onChangeTaskClick = { onIntent(DashboardIntent.OpenTaskSelectionSheet) },
                onCompleteTaskClick = { taskId -> onIntent(DashboardIntent.ToggleTaskCompleted(taskId)) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Daily Habits Section (Odatlar va seriyalar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = FocusIcons.Flame,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.dailyHabits.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = scheme.onSurfaceVariant.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        )
                    )
                }

                // + Yangi odat qo'shish tugmasi
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(scheme.primaryContainer)
                        .border(1.dp, scheme.primary.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .softClickable(
                            onClick = { onIntent(DashboardIntent.OpenAddHabitSheet) },
                            shape = RoundedCornerShape(8.dp),
                            pressedScale = 0.90f
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+ ${strings.addHabit}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (state.habits.isEmpty()) {
                    FocusEmptyState(
                        icon = FocusIcons.Flame,
                        title = strings.noHabitsYet,
                        subtitle = strings.noHabitsSubtitle,
                        actionLabel = "+ ${strings.addHabit}",
                        onActionClick = { onIntent(DashboardIntent.OpenAddHabitSheet) },
                        verticalPadding = 20.dp
                    )
                } else {
                    state.habits.forEach { habit ->
                        HabitCardItem(
                            habit = habit,
                            onStartFocus = { onIntent(DashboardIntent.StartHabitFocus(habit)) },
                            onToggleDone = { onIntent(DashboardIntent.ToggleHabitDone(habit.id)) },
                            onDelete = { onIntent(DashboardIntent.DeleteHabit(habit.id)) }
                        )
                    }
                }
            }
        } // End scrollable Column

        // 2. Pinned Translucent TopBar & Status Bar Layer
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
            FocusTopBar(onNotificationClick = onNotificationClick, hasUnread = hasUnreadNotifications)
        }
    } // End root Box

    // Modal BottomSheet for Adding Custom Habit
    if (state.isAddHabitSheetOpen) {
        AddHabitBottomSheet(
            onSave = { title, type, duration, time, icon ->
                onIntent(
                    DashboardIntent.CreateCustomHabit(
                        title = title,
                        type = type,
                        durationMinutes = duration,
                        scheduledTime = time,
                        iconType = icon
                    )
                )
            },
            onDismiss = { onIntent(DashboardIntent.CloseAddHabitSheet) }
        )
    }

    // Modal BottomSheet for Custom Time Selection
    if (state.isCustomTimeSheetOpen) {
        CustomTimePickerBottomSheet(
            currentMinutes = state.customMinutes,
            onApply = { minutes -> onIntent(DashboardIntent.SetCustomDuration(minutes)) },
            onDismiss = { onIntent(DashboardIntent.CloseCustomTimeSheet) }
        )
    }

    // Modal BottomSheet for Task Selection
    if (state.isTaskSelectionSheetOpen) {
        TaskSelectionBottomSheet(
            tasks = state.allTasks.filterNot { it.isCompleted },
            selectedTaskId = state.currentTask?.id,
            onSelectTask = { onIntent(DashboardIntent.SelectTask(it)) },
            onNavigateToTasks = {
                onIntent(DashboardIntent.CloseTaskSelectionSheet)
                onIntent(DashboardIntent.NavigateToTasks)
            },
            onDismiss = { onIntent(DashboardIntent.CloseTaskSelectionSheet) }
        )
    }
}
