package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Universal soft press affordance used across FocusFlow.
 * Replaces ugly, unclipped rectangular ripples with a smooth spring scale animation
 * and faint ink tint clipped perfectly to the component's exact border radius.
 * Guarantees 100% identical and polished feel on both Android and iOS.
 */
@Composable
fun Modifier.softClickable(
    onClick: () -> Unit,
    shape: Shape = RectangleShape,
    pressedScale: Float = 0.97f,
    enabled: Boolean = true,
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.76f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "soft-press-scale"
    )
    val tint by animateColorAsState(
        targetValue = if (pressed && enabled) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 100),
        label = "soft-press-tint"
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(tint)
        .clickable(
            interactionSource = source,
            indication = null, // Disable default unclipped rectangular ripple
            enabled = enabled,
            onClick = onClick
        )
}
