package uz.toshmatov.focus.feature.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.FocusTopBar
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalLanguageSelection
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.NotificationUiStrings
import uz.toshmatov.focus.core.localization.rememberNotificationUiStrings
import uz.toshmatov.focus.domain.model.HabitType
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.feature.notifications.component.InboxEmptyIllustration
import uz.toshmatov.focus.feature.notifications.component.InboxNotificationCard
import uz.toshmatov.focus.feature.notifications.component.InboxSegmentedControl
import uz.toshmatov.focus.feature.notifications.component.NotificationTestBanner
import uz.toshmatov.focus.feature.notifications.component.ScheduledReminderCard
import uz.toshmatov.focus.feature.notifications.inbox.InboxFeedState
import uz.toshmatov.focus.feature.notifications.inbox.InboxGroup
import uz.toshmatov.focus.feature.notifications.inbox.NotificationFeed
import uz.toshmatov.focus.feature.notifications.inbox.rememberInboxFeed
import uz.toshmatov.focus.isIosPlatform

private val ScreenPadding = 20.dp

@Composable
fun NotificationCenterRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    habitRepository: HabitRepository = koinInject(),
    taskRepository: TaskRepository = koinInject()
) {
    val strings = LocalStrings.current
    val ui = rememberNotificationUiStrings()
    val scheme = MaterialTheme.colorScheme
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val feed = rememberInboxFeed(ui)
    val habits by habitRepository.observeHabits().collectAsState(initial = emptyList())
    val tasks by taskRepository.observeTasks().collectAsState(initial = emptyList())

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showTestBanner by remember { mutableStateOf(false) }
    var enabledMap by remember { mutableStateOf(mapOf<String, Boolean>()) }

    // Aggregate reminders from habits and tasks (the "Scheduled" tab).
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
    val taskReminders = tasks.filter { !it.isCompleted && it.reminderTime != null }.map { task ->
        ScheduledReminderItem(
            id = task.id,
            title = task.title,
            time = task.reminderTime.orEmpty(),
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
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = topInset + 68.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "segments") {
                InboxSegmentedControl(
                    labels = listOf(ui.tabInbox, ui.tabScheduled),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                    badges = listOf(feed.unreadCount, 0),
                    modifier = Modifier.padding(horizontal = ScreenPadding).padding(bottom = 4.dp)
                )
            }

            if (tab == 0) {
                inboxItems(feed, ui)
            } else {
                scheduledItems(
                    reminders = allReminders,
                    statusTitle = ui.statusTitle,
                    showTestBanner = showTestBanner,
                    onSendTest = {
                        showTestBanner = true
                        feed.store.addTest()
                    },
                    onCloseBanner = { showTestBanner = false },
                    onCheckedChange = { id, checked -> enabledMap = enabledMap + (id to checked) }
                )
            }
        }

        // Pinned translucent top bar layer with back action.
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
            FocusTopBar(
                title = strings.notificationCenterTitle,
                onBack = onBack
            )
        }
    }
}

private fun LazyListScope.inboxItems(feed: InboxFeedState, ui: NotificationUiStrings) {
    item(key = "inbox-header") {
        InboxHeader(unread = feed.unreadCount, hasItems = feed.items.isNotEmpty(), ui = ui) {
            feed.store.markAllRead()
        }
    }
    if (feed.items.isEmpty()) {
        item(key = "inbox-empty") { InboxEmpty(ui) }
        return
    }
    val grouped = feed.items.groupBy { NotificationFeed.groupOf(it.atUtc, feed.nowUtc) }
    InboxGroup.entries.forEach { group ->
        val list = grouped[group] ?: return@forEach
        item(key = "group-$group") {
            GroupHeader(
                text = when (group) {
                    InboxGroup.TODAY -> ui.groupToday
                    InboxGroup.YESTERDAY -> ui.groupYesterday
                    InboxGroup.EARLIER -> ui.groupEarlier
                },
                modifier = Modifier.animateItem()
            )
        }
        items(list, key = { it.id }) { item ->
            val language = LocalLanguageSelection.current.language
            InboxNotificationCard(
                item = item,
                timeLabel = ui.relative(feed.nowUtc - item.atUtc, language),
                strings = ui,
                onRead = { feed.store.markRead(item.id) },
                onDismiss = { feed.store.dismiss(item.id) },
                modifier = Modifier
                    .animateItem()
                    .padding(horizontal = ScreenPadding)
            )
        }
    }
}

private fun LazyListScope.scheduledItems(
    reminders: List<ScheduledReminderItem>,
    statusTitle: String,
    showTestBanner: Boolean,
    onSendTest: () -> Unit,
    onCloseBanner: () -> Unit,
    onCheckedChange: (String, Boolean) -> Unit,
) {
    item(key = "status") {
        val strings = LocalStrings.current
        val scheme = MaterialTheme.colorScheme
        FocusCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding),
            contentPadding = 18.dp
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(FocusIcons.Bell, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusTitle,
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
                onClick = onSendTest,
                icon = FocusIcons.Bell,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    item(key = "test-banner") {
        NotificationTestBanner(
            visible = showTestBanner,
            onClose = onCloseBanner,
            modifier = Modifier.padding(horizontal = ScreenPadding)
        )
    }
    item(key = "scheduled-header") {
        GroupHeader(text = LocalStrings.current.scheduledReminders)
    }
    if (reminders.isEmpty()) {
        item(key = "scheduled-empty") {
            val strings = LocalStrings.current
            FocusEmptyState(
                icon = FocusIcons.Bell,
                title = strings.noRemindersYet,
                subtitle = strings.notificationCenterSubtitle,
                verticalPadding = 24.dp,
                modifier = Modifier.padding(horizontal = ScreenPadding)
            )
        }
    } else {
        items(reminders, key = { "scheduled-${it.id}" }) { reminder ->
            ScheduledReminderCard(
                reminder = reminder,
                onCheckedChange = { onCheckedChange(reminder.id, it) },
                modifier = Modifier.padding(horizontal = ScreenPadding)
            )
        }
    }
}

@Composable
private fun InboxHeader(unread: Int, hasItems: Boolean, ui: NotificationUiStrings, onMarkAll: () -> Unit) {
    if (!hasItems) return
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .padding(start = ScreenPadding + 4.dp, end = ScreenPadding - 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (unread > 0) ui.unread(unread) else ui.allRead,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
            color = scheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        AnimatedVisibility(visible = unread > 0, enter = fadeIn(), exit = fadeOut()) {
            val shape = RoundedCornerShape(10.dp)
            Row(
                modifier = Modifier
                    .softClickable(onClick = onMarkAll, shape = shape, pressedScale = 0.95f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(FocusIcons.Check, contentDescription = null, tint = scheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = ui.markAllRead,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                    color = scheme.secondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GroupHeader(text: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = if (isIosPlatform) text else text.uppercase(),
        style = if (isIosPlatform) {
            MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp)
        } else {
            MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        },
        color = if (isIosPlatform) scheme.onBackground else scheme.onSurfaceVariant.copy(alpha = 0.85f),
        modifier = modifier.padding(start = ScreenPadding + 4.dp, end = ScreenPadding, top = 10.dp, bottom = 2.dp)
    )
}

@Composable
private fun InboxEmpty(ui: NotificationUiStrings) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp)
            .padding(top = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        InboxEmptyIllustration()
        Spacer(Modifier.height(20.dp))
        Text(
            text = ui.emptyTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
            color = scheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = ui.emptyBody,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
