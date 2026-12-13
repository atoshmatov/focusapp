package uz.toshmatov.focus.feature.achievements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.toshmatov.focus.core.brand.GrowthAnimation
import uz.toshmatov.focus.core.brand.TomatreeMark
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.achievements
import uz.toshmatov.focus.domain.achievement.AchievementId

/** How long the banner stays before it leaves on its own. */
private const val BANNER_MS = 4500L

/**
 * Small congratulation under the status bar when achievements unlock. A soft light sweeps over the card
 * (no confetti). Several at once show the first one plus a "+N" badge. Taps open the achievements screen.
 */
@Composable
fun AchievementBanner(
    unlocked: List<AchievementId>,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Keep the last content while the banner slides out.
    var shown by remember { mutableStateOf(unlocked) }
    if (unlocked.isNotEmpty()) shown = unlocked
    LaunchedEffect(unlocked) {
        if (unlocked.isNotEmpty()) {
            delay(BANNER_MS)
            onDismiss()
        }
    }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    AnimatedVisibility(
        visible = unlocked.isNotEmpty(),
        enter = slideInVertically(tween(320)) { -it } + fadeIn(tween(320)),
        exit = slideOutVertically(tween(260)) { -it } + fadeOut(tween(200)),
        modifier = modifier.fillMaxWidth()
    ) {
        if (shown.isNotEmpty()) {
            BannerCard(
                id = shown.first(),
                extra = shown.size - 1,
                onClick = { onDismiss(); onOpen() },
                modifier = Modifier.padding(top = top + 8.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}

@Composable
private fun BannerCard(id: AchievementId, extra: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val texts = LocalStrings.current.achievements
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    val sweep by rememberInfiniteTransition().animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.surface)
            .border(1.5.dp, scheme.secondary, shape)
            .drawWithContent {
                drawContent()
                val x = size.width * sweep
                drawRect(
                    Brush.linearGradient(
                        listOf(Color.Transparent, scheme.secondary.copy(alpha = 0.16f), Color.Transparent),
                        start = Offset(x - size.height, 0f),
                        end = Offset(x + size.height, size.height)
                    )
                )
            }
            .semantics { liveRegion = LiveRegionMode.Polite }
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.98f)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).background(scheme.secondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(id.icon(), contentDescription = null, tint = scheme.onSecondary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = texts.bannerTitle,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = scheme.secondary
            )
            Text(
                text = texts.textOf(id).title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface,
                maxLines = 1
            )
        }
        TomatreeMark(size = 32.dp, animate = GrowthAnimation.Grow, replayKey = id)
        if (extra > 0) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = "+$extra",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = scheme.secondary
            )
        }
    }
}
