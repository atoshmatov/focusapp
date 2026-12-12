package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.CardIconButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.localization.rememberCardActionStrings
import uz.toshmatov.focus.core.design.components.HabitIconBadge
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.icon.HabitIcons
import uz.toshmatov.focus.core.design.icon.HabitTone
import uz.toshmatov.focus.core.design.icon.container
import uz.toshmatov.focus.core.design.icon.content
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.HabitType

/**
 * Daily habit row. Visual language that separates it from a task:
 * a round tonal icon badge wrapped in a *daily ring* (closes when done today), the habit's own tone
 * colour, and a streak chip. Tasks, by contrast, use a square checkbox + duration/reminder chips.
 */
@Composable
fun HabitCardItem(
    habit: HabitItem,
    onStartFocus: () -> Unit,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val cardStrings = rememberCardActionStrings()
    val icon = HabitIcons.resolve(habit.iconType)
    val accent = icon.tone.content()
    val done = habit.isCompletedToday

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        // Opaque blend: a translucent fill over the card's shadow lets the shadow bleed through.
        backgroundColor = if (done) icon.tone.container().copy(alpha = 0.4f).compositeOver(scheme.surface) else scheme.surface,
        borderColor = if (done) accent.copy(alpha = 0.35f) else scheme.outline,
        contentPadding = 12.dp
    ) {
        Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DailyRing(progress = if (done) 1f else 0f, tone = icon.tone, size = 50.dp) {
                HabitIconBadge(icon = icon, size = 40.dp, iconSize = 20.dp, done = done)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                )
                Spacer(Modifier.height(5.dp))
                val metaStyle = MaterialTheme.typography.bodySmall.copy(
                    color = scheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                )
                val streakText = "${habit.streakDays} ${strings.habitStreak}"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "${habit.scheduledTime}, $streakText"
                    }
                ) {
                    Icon(
                        if (habit.type == HabitType.FOCUS) FocusIcons.Timer else FocusIcons.Check,
                        null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    if (habit.type == HabitType.FOCUS) {
                        Text("${habit.durationMinutes} ${strings.minutesShort}", style = metaStyle, maxLines = 1)
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(FocusIcons.Clock, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(text = habit.scheduledTime, style = metaStyle, maxLines = 1)
                    Spacer(Modifier.width(8.dp))
                    StreakChip(habit.streakDays)
                }
            }

            Spacer(Modifier.width(6.dp))

            // Done toggle: circular (habit) — fills with the habit's tone.
            val checkScale by animateFloatAsState(
                if (done) 1f else 0.6f,
                spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
                label = "habit-check"
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .softClickable(onClick = onToggleDone, shape = CircleShape, pressedScale = 0.9f, role = Role.Checkbox)
                    .background(if (done) accent else scheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, if (done) accent else scheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Check,
                    contentDescription = strings.habitDone,
                    tint = if (done) icon.tone.container() else scheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            val s = if (done) checkScale else 1f
                            scaleX = s
                            scaleY = s
                        }
                )
            }

        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (habit.type == HabitType.FOCUS && !done) {
                StartFocusButton(
                    label = "${strings.startHabitSession} · ${habit.durationMinutes} ${strings.minutesShort}",
                    onClick = onStartFocus,
                    fill = icon.tone.container(),
                    tint = accent,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.width(4.dp))
            CardIconButton(
                icon = FocusIcons.Edit,
                contentDescription = cardStrings.edit,
                tint = scheme.onSurfaceVariant,
                onClick = onEdit
            )
            CardIconButton(
                icon = FocusIcons.Trash,
                contentDescription = strings.deleteHabit,
                tint = scheme.error.copy(alpha = 0.7f),
                onClick = onDelete
            )
        }
        }
    }
}

/** Full-width labelled start action: an icon-only play circle was easy to miss and unclear. */
@Composable
private fun StartFocusButton(
    label: String,
    onClick: () -> Unit,
    fill: androidx.compose.ui.graphics.Color,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.97f, role = Role.Button)
            .background(fill, shape)
            .border(1.dp, tint.copy(alpha = 0.22f), shape),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(FocusIcons.Play, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = tint
        )
    }
}

/** Thin ring around the badge: track in the tone container, arc in the tone colour (today's completion). */
@Composable
private fun DailyRing(progress: Float, tone: HabitTone, size: Dp, content: @Composable () -> Unit) {
    val animated by animateFloatAsState(
        progress,
        spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "daily-ring"
    )
    val track = tone.container()
    val arc = tone.content()
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val w = 2.5.dp.toPx()
            val inset = w / 2
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - w, this.size.height - w)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(w))
            if (animated > 0f) {
                drawArc(arc, -90f, 360f * animated, false, topLeft, arcSize, style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

@Composable
private fun StreakChip(days: Int) {
    val tone = HabitTone.AMBER
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(tone.container())
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(FocusIcons.Flame, null, tint = tone.content(), modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(2.dp))
        Text(
            text = days.toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
            color = tone.content(),
            maxLines = 1
        )
    }
}
