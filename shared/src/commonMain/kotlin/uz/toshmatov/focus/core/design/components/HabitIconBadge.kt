package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.icon.HabitIcon
import uz.toshmatov.focus.core.design.icon.HabitIcons
import uz.toshmatov.focus.core.design.icon.container
import uz.toshmatov.focus.core.design.icon.content
import uz.toshmatov.focus.core.design.theme.FocusTheme

/**
 * Soft round tonal badge for a habit icon: pastel container + deep glyph (bright glyph on a deep tint in dark),
 * with a hairline ring of the glyph colour so the badge holds its edge on white and dark cards alike.
 * [done] inverts it (glyph colour fills the circle) to read as "completed today".
 */
@Composable
fun HabitIconBadge(
    icon: HabitIcon,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = size * 0.5f,
    done: Boolean = false
) {
    val container = icon.tone.container()
    val content = icon.tone.content()
    val fill by animateColorAsState(if (done) content else container, tween(220), label = "badge-fill")
    val glyph by animateColorAsState(if (done) container else content, tween(220), label = "badge-glyph")
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fill)
            .border(0.75.dp, content.copy(alpha = if (done) 0f else 0.12f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon.vector,
            contentDescription = null,
            tint = glyph,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Preview
@Composable
private fun HabitIconBadgePreview() {
    FocusTheme {
        HabitIconBadge(HabitIcons.resolve("water"))
    }
}
