package uz.toshmatov.focus.feature.achievements

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import org.koin.compose.koinInject
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusTopBar
import uz.toshmatov.focus.core.design.components.FocusTopBarContentOffset
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.achievements
import uz.toshmatov.focus.domain.achievement.AchievementId
import uz.toshmatov.focus.domain.achievement.AchievementItem
import uz.toshmatov.focus.domain.achievement.AchievementTracker
import uz.toshmatov.focus.domain.achievement.AchievementsState

@Composable
fun AchievementsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    tracker: AchievementTracker = koinInject()
) {
    val state by tracker.state.collectAsState()
    AchievementsScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun AchievementsScreen(
    state: AchievementsState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val texts = LocalStrings.current.achievements
    val scheme = MaterialTheme.colorScheme
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // Unlocked first (stable, so the order inside each group stays the enum order).
    val items = state.items.sortedByDescending { it.unlockedAtUtc != null }

    Box(modifier = modifier.fillMaxSize().background(scheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = topInset + FocusTopBarContentOffset, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            SummaryCard(unlocked = state.unlockedCount, total = state.items.size, word = texts.unlockedWord)
            items.forEach { item -> AchievementCard(item) }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to scheme.background,
                        0.8f to scheme.background.copy(alpha = 0.96f),
                        1f to scheme.background.copy(alpha = 0.85f)
                    )
                )
                .padding(top = topInset)
                .padding(vertical = 6.dp)
        ) {
            FocusTopBar(title = texts.screenTitle, onBack = onBack)
        }
    }
}

@Composable
private fun SummaryCard(unlocked: Int, total: Int, word: String) {
    val scheme = MaterialTheme.colorScheme
    FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Text(
            text = "$unlocked / $total $word",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface
        )
        Spacer(Modifier.height(10.dp))
        ProgressBar(if (total == 0) 0f else unlocked.toFloat() / total)
    }
}

@Composable
private fun AchievementCard(item: AchievementItem) {
    val texts = LocalStrings.current.achievements
    val text = texts.textOf(item.id)
    val scheme = MaterialTheme.colorScheme
    val unlocked = item.unlockedAtUtc != null
    FocusCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = 14.dp,
        backgroundColor = if (unlocked) scheme.surface else scheme.surface,
        borderColor = if (unlocked) scheme.secondary.copy(alpha = 0.6f) else scheme.outline
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) scheme.secondary else scheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) item.id.icon() else FocusIcons.Lock,
                    contentDescription = null,
                    tint = if (unlocked) scheme.onSecondary else scheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface
                )
                Text(
                    text = text.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                if (unlocked) {
                    Text(
                        text = "${texts.unlockedOn}: ${formatDate(item.unlockedAtUtc)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.secondary
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressBar(item.progress.fraction, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${item.progress.current.coerceAtMost(item.progress.target)} / ${item.progress.target}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressBar(fraction: Float, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Box(modifier = modifier.fillMaxWidth().height(8.dp).clip(shape).background(scheme.surfaceVariant)) {
        if (fraction > 0f) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(8.dp).clip(shape).background(scheme.secondary))
        }
    }
}

internal fun AchievementId.icon(): ImageVector = when (this) {
    AchievementId.FIRST_POMODORO -> FocusIcons.Timer
    AchievementId.POMODORO_10, AchievementId.POMODORO_50, AchievementId.POMODORO_100 -> FocusIcons.Clock
    AchievementId.STREAK_3, AchievementId.STREAK_7, AchievementId.STREAK_30 -> FocusIcons.Flame
    AchievementId.FIRST_BUILDING, AchievementId.BUILDINGS_5 -> FocusIcons.Sparkle
    AchievementId.ALL_HABITS_7_DAYS -> FocusIcons.CalendarCheck
}

internal fun formatDate(utcMs: Long?): String {
    if (utcMs == null) return ""
    val d = Instant.fromEpochMilliseconds(utcMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${d.day.toString().padStart(2, '0')}.${(d.month.ordinal + 1).toString().padStart(2, '0')}.${d.year}"
}
