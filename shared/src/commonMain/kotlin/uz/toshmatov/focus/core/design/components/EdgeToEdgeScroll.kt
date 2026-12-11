package uz.toshmatov.focus.core.design.components

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Lets a horizontal scroller escape its parent's horizontal padding ([horizontal] on each side), so
 * items scroll all the way to the screen/sheet edge instead of being cut at the padding line.
 * Pair it with the same value as the scroller's *inner* padding (`contentPadding` / padding after
 * `horizontalScroll`), so at rest the first and last items still sit on the content keyline.
 *
 *     Row(Modifier.bleedHorizontally(24.dp).horizontalScroll(state).padding(horizontal = 24.dp)) { ... }
 */
fun Modifier.bleedHorizontally(horizontal: Dp): Modifier = layout { measurable, constraints ->
    val extra = (horizontal * 2).roundToPx()
    if (!constraints.hasBoundedWidth) {
        val p = measurable.measure(constraints)
        return@layout layout(p.width, p.height) { p.place(0, 0) }
    }
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = (constraints.minWidth + extra),
            maxWidth = constraints.maxWidth + extra
        )
    )
    val width = (placeable.width - extra).coerceAtLeast(0)
    layout(width, placeable.height) { placeable.place(-extra / 2, 0) }
}

/**
 * Soft fade at the ends of a horizontal scroller, only on a side that can still scroll,
 * so the resting first/last item is never dimmed.
 */
fun Modifier.horizontalEdgeFade(state: ScrollState, fade: Dp = 20.dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val f = fade.toPx().coerceAtMost(size.width / 2)
        if (f <= 0f) return@drawWithContent
        val start = state.canScrollBackward
        val end = state.canScrollForward
        if (!start && !end) return@drawWithContent
        val w = size.width
        drawRect(
            brush = Brush.horizontalGradient(
                0f to if (start) Color.Transparent else Color.Black,
                f / w to Color.Black,
                1f - f / w to Color.Black,
                1f to if (end) Color.Transparent else Color.Black
            ),
            blendMode = BlendMode.DstIn
        )
    }
