package uz.toshmatov.focus.core.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.remember

/**
 * Android press ink: the calm accent (CalmMint / MintGlow) instead of grey, at 12-16% so it reads clearly
 * on ivory and deep-forest surfaces without looking like a stain. iOS never draws a ripple (see softClickable).
 */
private val FocusRippleAlpha = RippleAlpha(
    draggedAlpha = 0.16f,
    focusedAlpha = 0.12f,
    hoveredAlpha = 0.08f,
    pressedAlpha = 0.14f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: AccentPalette = AccentPalette.CALM,
    content: @Composable () -> Unit
) {
    val colorScheme = remember(palette, darkTheme) { palette.colorScheme(darkTheme) }

    val fonts = rememberFocusFonts()
    val typography = remember(fonts) { focusTypography(fonts) }
    val textStyles = remember(fonts) { focusTextStyles(fonts) }

    CompositionLocalProvider(
        LocalFocusFonts provides fonts,
        LocalFocusTextStyles provides textStyles,
        LocalRippleConfiguration provides RippleConfiguration(
            color = colorScheme.secondary,
            rippleAlpha = FocusRippleAlpha
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = FocusShapes,
            content = content
        )
    }
}

/** Warning amber that keeps >= 4.5:1 on the surface: the deeper amber on light backgrounds, the lighter one on dark. */
@Composable
@ReadOnlyComposable
fun warningColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) AmberDark else WarningAmber
