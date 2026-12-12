package uz.toshmatov.focus.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.isIosPlatform

/** Visual weight of a [FocusIconButton]. */
enum class FocusIconButtonStyle {
    /** Material standard icon button: bare glyph, 40dp circular ripple (Android navigation icon). */
    Plain,

    /** Soft tonal circle (Android trailing actions such as the bell). */
    Tonal,

    /** iOS 26 "Liquid Glass" capsule: translucent fill, hairline light border, soft drop shadow. */
    Glass,
}

/**
 * Icon button shared by top bars and inner screens.
 *
 * - Android: 48dp touch target, 40dp circle; the press is a bounded accent ripple clipped to that circle.
 * - iOS: [FocusIconButtonStyle.Glass] is a 44pt glass circle (== touch target); press = spring scale 0.94 + dim.
 *
 * The visual circle is centred in the touch target, so callers align on the touch target and keep
 * optical alignment with [FocusIconButtonDefaults] insets.
 */
@Composable
fun FocusIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
    style: FocusIconButtonStyle = FocusIconButtonDefaults.trailingStyle(),
    tint: Color? = null,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val glass = style == FocusIconButtonStyle.Glass
    val touch = if (glass) FocusIconButtonDefaults.GlassSize else FocusIconButtonDefaults.TouchTarget
    val circle = if (glass) FocusIconButtonDefaults.GlassSize else FocusIconButtonDefaults.CircleSize

    Box(
        modifier = modifier
            .size(touch)
            .alpha(if (enabled) 1f else 0.38f)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(circle)
                .softClickable(
                    onClick = onClick,
                    enabled = enabled,
                    shape = CircleShape,
                    pressedScale = 0.94f,
                    role = Role.Button,
                    clipToShape = !glass
                )
                .then(
                    when (style) {
                        FocusIconButtonStyle.Plain -> Modifier
                        FocusIconButtonStyle.Tonal -> Modifier.background(scheme.surfaceVariant.copy(alpha = 0.7f))
                        FocusIconButtonStyle.Glass -> Modifier.glassSurface(CircleShape, shadow = false)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint ?: scheme.onSurface,
                modifier = Modifier.size(if (style == FocusIconButtonStyle.Plain) 24.dp else 20.dp)
            )
        }
        if (badge) {
            // Ringed dot so it stays crisp on glass, tonal and plain backgrounds alike.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        top = if (glass) 7.dp else 10.dp,
                        end = if (glass) 7.dp else 10.dp
                    )
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(scheme.background)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(scheme.error)
            )
        }
    }
}

object FocusIconButtonDefaults {
    val TouchTarget: Dp = 48.dp
    val CircleSize: Dp = 40.dp
    val GlassSize: Dp = 44.dp

    fun leadingStyle(isIos: Boolean = isIosPlatform): FocusIconButtonStyle =
        if (isIos) FocusIconButtonStyle.Glass else FocusIconButtonStyle.Plain

    fun trailingStyle(isIos: Boolean = isIosPlatform): FocusIconButtonStyle =
        if (isIos) FocusIconButtonStyle.Glass else FocusIconButtonStyle.Tonal
}

/**
 * iOS 26 Liquid Glass approximation without a real backdrop blur (Compose MP cannot sample the
 * UIKit backdrop): a translucent surface tint, a top-lit sheen, a hairline light rim and a soft,
 * wide, low-alpha drop shadow. Light and dark get separately tuned alphas.
 */
@Composable
fun Modifier.glassSurface(
    shape: androidx.compose.ui.graphics.Shape,
    shadow: Boolean = true,
    elevation: Dp = 10.dp,
): Modifier {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    // Without a real backdrop blur, a translucent fill only reveals the drop shadow underneath (a dark
    // inner rectangle). Pre-blend the tint over the screen background so the glass stays clean.
    val fill = (if (dark) scheme.surfaceVariant.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.68f))
        .compositeOver(scheme.background)
    val sheen = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (dark) 0.10f else 0.55f),
        0.55f to Color.White.copy(alpha = 0f),
    )
    val rim = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (dark) 0.22f else 0.95f),
        1f to (if (dark) Color.White.copy(alpha = 0.05f) else scheme.outline.copy(alpha = 0.55f)),
    )
    val shadowColor = if (dark) Color.Black.copy(alpha = 0.55f) else scheme.primary.copy(alpha = 0.16f)
    return this
        .then(
            if (shadow) Modifier.shadow(elevation, shape, clip = false, ambientColor = shadowColor, spotColor = shadowColor)
            else Modifier.glassDropShadow(shape, shadowColor)
        )
        .clip(shape)
        .background(fill)
        .background(sheen)
        .border(0.75.dp, rim, shape)
}

/** Small-control variant: a tight 4dp halo so 44pt circles float without a heavy cast shadow. */
private fun Modifier.glassDropShadow(shape: androidx.compose.ui.graphics.Shape, color: Color): Modifier =
    shadow(elevation = 4.dp, shape = shape, clip = false, ambientColor = color, spotColor = color)
