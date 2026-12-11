package uz.toshmatov.focus.feature.notifications.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.glassSurface
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.icon.HabitIcons
import uz.toshmatov.focus.core.design.icon.HabitTone
import uz.toshmatov.focus.core.design.icon.container
import uz.toshmatov.focus.core.design.icon.content
import uz.toshmatov.focus.core.localization.NotificationUiStrings
import uz.toshmatov.focus.feature.notifications.inbox.InboxKind
import uz.toshmatov.focus.feature.notifications.inbox.InboxNotification
import uz.toshmatov.focus.isIosPlatform

/** Tonal identity of each notification kind (shared palette with habit icons). */
internal fun InboxKind.tone(): HabitTone = when (this) {
    InboxKind.TASK_REMINDER -> HabitTone.SKY
    InboxKind.HABIT_REMINDER -> HabitTone.MINT
    InboxKind.SESSION_DONE -> HabitTone.TEAL
    InboxKind.ACHIEVEMENT -> HabitTone.AMBER
    InboxKind.SYSTEM -> HabitTone.LAVENDER
}

internal fun InboxKind.label(strings: NotificationUiStrings): String = when (this) {
    InboxKind.TASK_REMINDER -> strings.kindTask
    InboxKind.HABIT_REMINDER -> strings.kindHabit
    InboxKind.SESSION_DONE -> strings.kindSession
    InboxKind.ACHIEVEMENT -> strings.kindAchievement
    InboxKind.SYSTEM -> strings.kindSystem
}

private fun InboxNotification.glyph(): ImageVector = when (kind) {
    InboxKind.TASK_REMINDER -> FocusIcons.Tasks
    InboxKind.HABIT_REMINDER -> HabitIcons.resolve(iconId).vector
    InboxKind.SESSION_DONE -> FocusIcons.Timer
    InboxKind.ACHIEVEMENT -> FocusIcons.Flame
    InboxKind.SYSTEM -> FocusIcons.Bell
}

/**
 * One inbox row. Swipe right-to-left dismisses; tap marks it read.
 * - Android: Material tonal card (16dp), unread = white surface + 3dp accent strip in the kind colour;
 *   read = recessed tonal fill. Circle icon badge.
 * - iOS: 22pt glass-light card, squircle icon badge, unread = accent dot (Mail style).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxNotificationCard(
    item: InboxNotification,
    timeLabel: String,
    strings: NotificationUiStrings,
    onRead: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isIos: Boolean = isIosPlatform,
) {
    val shape: Shape = RoundedCornerShape(if (isIos) 22.dp else 16.dp)
    val swipe = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = swipe,
        enableDismissFromStartToEnd = false,
        onDismiss = { onDismiss() },
        modifier = modifier.semantics {
            customActions = listOf(CustomAccessibilityAction(strings.dismiss) { onDismiss(); true })
        },
        backgroundContent = {
            // Only while swiping: translucent (glass / read) cards must not show the trash through them at rest.
            if (swipe.dismissDirection != SwipeToDismissBoxValue.EndToStart) return@SwipeToDismissBox
            val progress = if (swipe.dismissDirection == SwipeToDismissBoxValue.EndToStart) swipe.progress else 0f
            val iconScale by animateFloatAsState(if (progress > 0.35f) 1.1f else 0.85f, label = "dismiss-icon")
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f + 0.5f * progress))
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = FocusIcons.Trash,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                )
            }
        }
    ) {
        CardBody(item, timeLabel, strings, shape, onRead, isIos)
    }
}

@Composable
private fun CardBody(
    item: InboxNotification,
    timeLabel: String,
    strings: NotificationUiStrings,
    shape: Shape,
    onRead: () -> Unit,
    isIos: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    val tone = item.kind.tone()
    val accent = tone.content()
    val unread = !item.isRead
    val androidFill by animateColorAsState(
        if (unread) scheme.surface else scheme.surfaceVariant.copy(alpha = 0.45f).compositeOver(scheme.background),
        label = "inbox-fill"
    )

    val surface = if (isIos) {
        Modifier.glassSurface(shape, shadow = true, elevation = if (unread) 6.dp else 2.dp)
    } else {
        Modifier
            .clip(shape)
            .background(androidFill)
            .border(1.dp, if (unread) scheme.outline.copy(alpha = 0.6f) else Color.Transparent, shape)
            .drawBehind {
                // Unread accent strip, flush with the card's left edge (clipped by the shape).
                if (unread) drawRect(accent, size = Size(3.dp.toPx(), size.height))
            }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .softClickable(onClick = onRead, shape = shape, pressedScale = 0.98f, clipToShape = !isIos)
            .then(surface)
            .padding(start = if (isIos) 14.dp else 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(if (isIos) RoundedCornerShape(12.dp) else CircleShape)
                    .background(tone.container())
                    .border(0.75.dp, accent.copy(alpha = 0.14f), if (isIos) RoundedCornerShape(12.dp) else CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.glyph(), contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = if (unread) scheme.onSurface else scheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (unread) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isIos) scheme.secondary else accent)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                    color = scheme.onSurfaceVariant.copy(alpha = if (unread) 1f else 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = item.kind.label(strings),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                        color = accent,
                        maxLines = 1
                    )
                    Box(
                        Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(scheme.onSurfaceVariant.copy(alpha = 0.5f))
                    )
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium, fontSize = 11.sp),
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Soft concentric-ring illustration with a bell, for the empty inbox. */
@Composable
fun InboxEmptyIllustration(modifier: Modifier = Modifier) {
    val tone = HabitTone.MINT
    val accent = tone.content()
    val fill = tone.container()
    Box(modifier = modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(132.dp)
                .clip(CircleShape)
                .background(fill.copy(alpha = 0.35f))
        )
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(fill.copy(alpha = 0.7f))
                .border(1.dp, accent.copy(alpha = 0.10f), CircleShape)
        )
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(fill)
                .border(1.dp, accent.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(FocusIcons.Bell, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
        }
        // Two quiet "sparkle" dots, deliberately off-axis.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 22.dp, end = 20.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(HabitTone.AMBER.content().copy(alpha = 0.75f))
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 26.dp, start = 18.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.5f))
        )
    }
}

