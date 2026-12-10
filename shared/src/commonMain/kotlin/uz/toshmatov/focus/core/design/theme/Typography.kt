package uz.toshmatov.focus.core.design.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import focusapp.shared.generated.resources.Res
import focusapp.shared.generated.resources.lora_bold
import focusapp.shared.generated.resources.lora_italic
import focusapp.shared.generated.resources.lora_medium
import focusapp.shared.generated.resources.lora_semibold
import focusapp.shared.generated.resources.manrope_bold
import focusapp.shared.generated.resources.manrope_medium
import focusapp.shared.generated.resources.manrope_semibold
import focusapp.shared.generated.resources.nunito_sans_bold
import focusapp.shared.generated.resources.nunito_sans_regular
import focusapp.shared.generated.resources.nunito_sans_semibold
import org.jetbrains.compose.resources.Font

/**
 * Three role-based families:
 *  - Manrope    -> numbers (timer, stats, ruler)
 *  - Lora       -> titles, building / mahalla names, calm/italic messages
 *  - Nunito Sans-> body, buttons, labels, chips, shield screen
 */
@Immutable
class FocusFonts(
    val manrope: FontFamily,
    val lora: FontFamily,
    val nunito: FontFamily
)

@Composable
fun rememberFocusFonts(): FocusFonts {
    val manrope = FontFamily(
        Font(Res.font.manrope_medium, FontWeight.Medium),
        Font(Res.font.manrope_semibold, FontWeight.SemiBold),
        Font(Res.font.manrope_bold, FontWeight.Bold)
    )
    val lora = FontFamily(
        Font(Res.font.lora_medium, FontWeight.Medium),
        Font(Res.font.lora_semibold, FontWeight.SemiBold),
        Font(Res.font.lora_bold, FontWeight.Bold),
        // Static italic file is the Regular-weight italic; used for every weight asked with Italic.
        Font(Res.font.lora_italic, FontWeight.Normal, FontStyle.Italic),
        Font(Res.font.lora_italic, FontWeight.Medium, FontStyle.Italic)
    )
    val nunito = FontFamily(
        Font(Res.font.nunito_sans_regular, FontWeight.Normal),
        Font(Res.font.nunito_sans_semibold, FontWeight.SemiBold),
        Font(Res.font.nunito_sans_bold, FontWeight.Bold)
    )
    return androidx.compose.runtime.remember(manrope, lora, nunito) { FocusFonts(manrope, lora, nunito) }
}

/** Role styles (font + size + tabular digits where relevant). Colors are NOT set; callers pass color. */
@Immutable
class FocusTextStyleSet(
    val timerDisplay: TextStyle,
    val timerCaption: TextStyle,
    val stat: TextStyle,
    val quote: TextStyle,
    val buildingName: TextStyle,
    val comfortMessage: TextStyle,
    val shieldTitle: TextStyle,
    val sectionTitle: TextStyle,
    val rulerLabel: TextStyle,
    val bigDuration: TextStyle,
    val screenTitle: TextStyle
)

private fun focusTextStyleSet(f: FocusFonts) = FocusTextStyleSet(
    timerDisplay = TextStyle(
        fontFamily = f.manrope, fontWeight = FontWeight.Bold, fontSize = 40.sp,
        letterSpacing = (-1).sp, fontFeatureSettings = "tnum"
    ),
    timerCaption = TextStyle(
        fontFamily = f.nunito, fontWeight = FontWeight.Normal, fontSize = 17.sp,
        lineHeight = 26.sp, letterSpacing = 0.15.sp, textAlign = TextAlign.Center
    ),
    stat = TextStyle(
        fontFamily = f.manrope, fontWeight = FontWeight.Bold, fontSize = 24.sp,
        fontFeatureSettings = "tnum"
    ),
    quote = TextStyle(
        fontFamily = f.lora, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center
    ),
    buildingName = TextStyle(
        fontFamily = f.lora, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 24.sp
    ),
    comfortMessage = TextStyle(
        fontFamily = f.lora, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp
    ),
    shieldTitle = TextStyle(
        fontFamily = f.nunito, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp
    ),
    sectionTitle = TextStyle(
        fontFamily = f.lora, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp
    ),
    rulerLabel = TextStyle(
        fontFamily = f.manrope, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
        fontFeatureSettings = "tnum"
    ),
    bigDuration = TextStyle(
        fontFamily = f.manrope, fontWeight = FontWeight.Bold, fontSize = 64.sp,
        letterSpacing = (-1).sp, fontFeatureSettings = "tnum"
    ),
    screenTitle = TextStyle(
        fontFamily = f.lora, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp
    )
)

internal val LocalFocusFonts = compositionLocalOf<FocusFonts> { error("FocusTheme missing") }
internal val LocalFocusTextStyles = compositionLocalOf<FocusTextStyleSet> { error("FocusTheme missing") }

object FocusTextStyles {
    val TimerDisplay: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.timerDisplay
    val TimerCaption: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.timerCaption
    val Stat: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.stat
    val Quote: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.quote
    val BuildingName: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.buildingName
    val ComfortMessage: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.comfortMessage
    val ShieldTitle: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.shieldTitle
    val SectionTitle: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.sectionTitle
    val RulerLabel: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.rulerLabel
    val BigDuration: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.bigDuration
    val ScreenTitle: TextStyle @Composable @ReadOnlyComposable get() = LocalFocusTextStyles.current.screenTitle
}

internal fun focusTextStyles(fonts: FocusFonts): FocusTextStyleSet = focusTextStyleSet(fonts)

internal fun focusTypography(f: FocusFonts) = Typography(
    displayLarge = TextStyle(fontFamily = f.lora, fontWeight = FontWeight.Bold, fontSize = 64.sp, lineHeight = 72.sp, letterSpacing = (-1.0).sp),
    displayMedium = TextStyle(fontFamily = f.lora, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 56.sp, letterSpacing = (-0.5).sp),
    displaySmall = TextStyle(fontFamily = f.lora, fontWeight = FontWeight.SemiBold, fontSize = 38.sp, lineHeight = 46.sp, letterSpacing = (-0.25).sp),
    headlineLarge = TextStyle(fontFamily = f.lora, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.2).sp),
    headlineMedium = TextStyle(fontFamily = f.lora, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 34.sp, letterSpacing = 0.sp),
    headlineSmall = TextStyle(fontFamily = f.lora, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleLarge = TextStyle(fontFamily = f.lora, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp, letterSpacing = 0.1.sp),
    titleSmall = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 26.sp, letterSpacing = 0.15.sp),
    bodyMedium = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.2.sp),
    bodySmall = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.25.sp),
    labelLarge = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontFamily = f.nunito, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.3.sp)
)
