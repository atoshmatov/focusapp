package uz.toshmatov.focus.core.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ForestInk,
    onPrimary = WarmIvory,
    primaryContainer = CalmMintLight,
    onPrimaryContainer = ForestInk,
    secondary = CalmMint,
    onSecondary = Color.White,
    secondaryContainer = SageSubtle,
    onSecondaryContainer = ForestInk,
    tertiary = CalmMint,
    onTertiary = Color.White,
    background = WarmIvory,
    onBackground = ForestInk,
    surface = PureWhite,
    onSurface = ForestInk,
    surfaceVariant = SoftSage,
    onSurfaceVariant = Charcoal,
    outline = BorderSubtle,
    outlineVariant = SageSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = MintGlow,
    onPrimary = DeepForest,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = IvoryText,
    secondary = MintGlow,
    onSecondary = DeepForest,
    secondaryContainer = MutedSageDark,
    onSecondaryContainer = IvoryText,
    tertiary = MintGlow,
    onTertiary = DeepForest,
    background = DeepForest,
    onBackground = IvoryText,
    surface = DarkCharcoal,
    onSurface = IvoryText,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = SoftGreyText,
    outline = DarkBorder,
    outlineVariant = MutedSageDark
)

@Composable
fun FocusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val fonts = rememberFocusFonts()
    val typography = remember(fonts) { focusTypography(fonts) }
    val textStyles = remember(fonts) { focusTextStyles(fonts) }

    CompositionLocalProvider(
        LocalFocusFonts provides fonts,
        LocalFocusTextStyles provides textStyles
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = FocusShapes,
            content = content
        )
    }
}
