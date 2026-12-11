package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import uz.toshmatov.focus.isIosPlatform

/**
 * Universal press affordance used across FocusFlow, tuned per platform.
 *
 * - **Android**: a bounded Material ripple clipped to [shape] (theme accent at 12-16% alpha, see
 *   `FocusTheme`'s ripple configuration), plus a gentle half-strength spring scale so the press still feels physical.
 * - **iOS**: no ripple (iOS never shows ink). A spring scale to [pressedScale] + a dim to ~70% opacity,
 *   exactly like a UIKit highlighted state.
 *
 * Put it **first** in a component's chain when the whole surface (background, border) should scale;
 * put it after `background()` when only the content should react.
 *
 * @param rippleColor Android only. Use it on filled surfaces (e.g. `onPrimary` on a primary button);
 *        [Color.Unspecified] = theme accent.
 */
@Composable
fun Modifier.softClickable(
    onClick: () -> Unit,
    shape: Shape = RectangleShape,
    pressedScale: Float = 0.97f,
    enabled: Boolean = true,
    rippleColor: Color = Color.Unspecified,
    role: Role? = null,
    /** iOS only: false lets a following `shadow()` render outside the shape (no ripple to bound there). */
    clipToShape: Boolean = true,
    isIos: Boolean = isIosPlatform,
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val active = pressed && enabled
    // Android keeps only half of the scale travel: the ripple carries the feedback, the scale adds weight.
    val targetScale = if (!active) 1f else if (isIos) pressedScale else 1f - (1f - pressedScale) * 0.5f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "soft-press-scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (active && isIos) 0.7f else 1f,
        animationSpec = spring(dampingRatio = 1f, stiffness = if (active) Spring.StiffnessHigh else Spring.StiffnessMediumLow),
        label = "soft-press-alpha"
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
        }
        .then(if (clipToShape || !isIos) Modifier.clip(shape) else Modifier)
        .clickable(
            interactionSource = source,
            indication = if (isIos) null else ripple(color = rippleColor),
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}
