package uz.toshmatov.focus.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.HabitType
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.feature.notifications.component.NotificationTestBanner
import uz.toshmatov.focus.feature.notifications.component.ScheduledReminderCard

@Composable
fun NotificationCenterRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    habitRepository: HabitRepository = koinInject(),
    taskRepository: TaskRepository = koinInject()
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val habits by habitRepository.observeHabits().collectAsState(initial = emptyList())
    val tasks by taskRepository.observeTasks().collectAsState(initial = emptyList())

    var showTestBanner by remember { mutableStateOf(false) }
    var enabledMap by remember { mutableStateOf(mapOf<String, Boolean>()) }

    // Aggregate reminders from habits and tasks
    val habitReminders = habits.map { habit ->
        val sub = if (habit.type == HabitType.FOCUS) {
            "${habit.durationMinutes} ${strings.minutesShort} • ${strings.habitFocusType}"
        } else {
            strings.habitTodoType
        }
        ScheduledReminderItem(
            id = habit.id,
            title = habit.title,
            time = habit.scheduledTime,
            subtitle = sub,
            isHabit = true,
            isEnabled = enabledMap[habit.id] ?: true
        )
    }

    val taskReminders = tasks.filter { !it.isCompleted }.mapIndexed { index, task ->
        val hour = (9 + index * 2) % 24
        val timeStr = "${hour.toString().padStart(2, '0')}:00"
        ScheduledReminderItem(
            id = task.id,
            title = task.title,
            time = timeStr,
            subtitle = "${task.durationMinutes} ${strings.minutesShort} • ${strings.tasksTitle}",
            isHabit = false,
            isEnabled = enabledMap[task.id] ?: true
        )
    }

    val allReminders = (habitReminders + taskReminders).sortedBy { it.time }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(
                top = topInset + 54.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Notification Status Card
            item {
                FocusCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 18.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = FocusIcons.Bell,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bildirishnomalar Faol",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = scheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = strings.notificationCenterSubtitle,
                                style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    CalmPrimaryButton(
                        text = strings.sendTestNotification,
                        onClick = { showTestBanner = true },
                        icon = FocusIcons.Bell,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Live Test Notification Simulation Banner
            item {
                NotificationTestBanner(
                    visible = showTestBanner,
                    onClose = { showTestBanner = false }
                )
            }

            // Section Header
            item {
                Text(
                    text = strings.scheduledReminders.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurfaceVariant.copy(alpha = 0.85f),
                        letterSpacing = 1.1.sp
                    ),
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }

            if (allReminders.isEmpty()) {
                item {
                    FocusEmptyState(
                        icon = FocusIcons.Bell,
                        title = strings.noRemindersYet,
                        subtitle = strings.notificationCenterSubtitle,
                        verticalPadding = 24.dp
                    )
                }
            } else {
                items(allReminders, key = { it.id }) { reminder ->
                    ScheduledReminderCard(
                        reminder = reminder,
                        onCheckedChange = { isChecked ->
                            enabledMap = enabledMap + (reminder.id to isChecked)
                        }
                    )
                }
            }
        }

        // Pinned Translucent TopBar Layer with Back Action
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
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(scheme.surface)
                            .border(1.dp, scheme.outline, CircleShape)
                            .softClickable(
                                onClick = onBack,
                                shape = CircleShape,
                                pressedScale = 0.88f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = FocusIcons.Back,
                            contentDescription = "Back",
                            tint = scheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = strings.notificationCenterTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = scheme.onBackground
                        )
                    )
                }
            }
        }
    }
}
