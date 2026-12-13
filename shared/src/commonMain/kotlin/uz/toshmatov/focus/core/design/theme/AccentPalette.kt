package uz.toshmatov.focus.core.design.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * The surface + accent colours of one theme in one brightness. Every screen reads these through
 * `MaterialTheme.colorScheme`, so a palette change repaints the whole app without touching a screen.
 */
class PaletteTones(
    val background: Color,
    val surface: Color,
    /** Chips, selected tiles, elevated cards. */
    val surfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    /** Primary text. */
    val ink: Color,
    /** Secondary text. */
    val inkSoft: Color,
    /** Brand colour for fills and buttons (dark ink in light mode, glowing accent in dark mode). */
    val primary: Color,
    val onPrimary: Color,
    /** Accent for progress, rings and highlights. */
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val accentSubtle: Color
)

/**
 * Accent palettes the user can pick in Settings. [CALM] is the original Calm Organic look; the others re-tint
 * backgrounds, borders and the accent, in both light and dark mode. Stored by [id] in the preferences.
 */
enum class AccentPalette(val id: String, val light: PaletteTones, val dark: PaletteTones) {
    CALM(
        id = "calm",
        light = PaletteTones(
            background = WarmIvory, surface = PureWhite, surfaceVariant = SoftSage, outline = BorderSubtle,
            outlineVariant = SageSubtle, ink = ForestInk, inkSoft = Charcoal, primary = ForestInk, onPrimary = WarmIvory,
            accent = CalmMint, onAccent = Color.White, accentContainer = CalmMintLight, accentSubtle = SageSubtle
        ),
        dark = PaletteTones(
            background = DeepForest, surface = DarkCharcoal, surfaceVariant = DarkSurfaceElevated, outline = DarkBorder,
            outlineVariant = MutedSageDark, ink = IvoryText, inkSoft = SoftGreyText, primary = MintGlow, onPrimary = DeepForest,
            accent = MintGlow, onAccent = DeepForest, accentContainer = DarkSurfaceElevated, accentSubtle = MutedSageDark
        )
    ),
    SAGE(
        id = "sage",
        light = PaletteTones(
            background = Color(0xFFF3F5EC), surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFE0E7D2),
            outline = Color(0xFFCBD3BA), outlineVariant = Color(0xFFEAEFE0), ink = Color(0xFF1F2A1C),
            inkSoft = Color(0xFF3A4733), primary = Color(0xFF1F2A1C), onPrimary = Color(0xFFF3F5EC),
            accent = Color(0xFF4A6A2F), onAccent = Color.White, accentContainer = Color(0xFFE3EBD6),
            accentSubtle = Color(0xFFEAEFE0)
        ),
        dark = PaletteTones(
            background = Color(0xFF11150E), surface = Color(0xFF1A2015), surfaceVariant = Color(0xFF242C1D),
            outline = Color(0xFF2E3825), outlineVariant = Color(0xFF2A3322), ink = Color(0xFFF3F6EC),
            inkSoft = Color(0xFFB0BBA2), primary = Color(0xFFA6CC7E), onPrimary = Color(0xFF11150E),
            accent = Color(0xFFA6CC7E), onAccent = Color(0xFF11150E), accentContainer = Color(0xFF242C1D),
            accentSubtle = Color(0xFF2A3322)
        )
    ),
    OCEAN(
        id = "ocean",
        light = PaletteTones(
            background = Color(0xFFEFF5F9), surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFD6E5EE),
            outline = Color(0xFFC0D2DE), outlineVariant = Color(0xFFE4F0F7), ink = Color(0xFF0E2233),
            inkSoft = Color(0xFF2A3F50), primary = Color(0xFF0E2233), onPrimary = Color(0xFFEFF5F9),
            accent = Color(0xFF14628F), onAccent = Color.White, accentContainer = Color(0xFFD9ECF6),
            accentSubtle = Color(0xFFE4F0F7)
        ),
        dark = PaletteTones(
            background = Color(0xFF0A1219), surface = Color(0xFF111E29), surfaceVariant = Color(0xFF192B3A),
            outline = Color(0xFF223748), outlineVariant = Color(0xFF1E3142), ink = Color(0xFFF1F6FA),
            inkSoft = Color(0xFF9FB4C4), primary = Color(0xFF5FB4E8), onPrimary = Color(0xFF0A1219),
            accent = Color(0xFF5FB4E8), onAccent = Color(0xFF0A1219), accentContainer = Color(0xFF192B3A),
            accentSubtle = Color(0xFF1E3142)
        )
    ),
    SUNSET(
        id = "sunset",
        light = PaletteTones(
            background = Color(0xFFFAF3EC), surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFF1DFD0),
            outline = Color(0xFFE2CDBB), outlineVariant = Color(0xFFFCEBDF), ink = Color(0xFF2E1810),
            inkSoft = Color(0xFF4A3226), primary = Color(0xFF2E1810), onPrimary = Color(0xFFFAF3EC),
            accent = Color(0xFFA83F16), onAccent = Color.White, accentContainer = Color(0xFFFBE3D4),
            accentSubtle = Color(0xFFFCEBDF)
        ),
        dark = PaletteTones(
            background = Color(0xFF17100C), surface = Color(0xFF22170F), surfaceVariant = Color(0xFF2E2016),
            outline = Color(0xFF3E2C20), outlineVariant = Color(0xFF35261B), ink = Color(0xFFFAF4EF),
            inkSoft = Color(0xFFC4AE9F), primary = Color(0xFFFF9E6B), onPrimary = Color(0xFF17100C),
            accent = Color(0xFFFF9E6B), onAccent = Color(0xFF17100C), accentContainer = Color(0xFF2E2016),
            accentSubtle = Color(0xFF35261B)
        )
    ),
    LAVENDER(
        id = "lavender",
        light = PaletteTones(
            background = Color(0xFFF5F2FA), surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFE4DDF2),
            outline = Color(0xFFD3CAE4), outlineVariant = Color(0xFFEFEAF9), ink = Color(0xFF1F1830),
            inkSoft = Color(0xFF3B3350), primary = Color(0xFF1F1830), onPrimary = Color(0xFFF5F2FA),
            accent = Color(0xFF6446B4), onAccent = Color.White, accentContainer = Color(0xFFE9E2F7),
            accentSubtle = Color(0xFFEFEAF9)
        ),
        dark = PaletteTones(
            background = Color(0xFF120F1A), surface = Color(0xFF1B1726), surfaceVariant = Color(0xFF272135),
            outline = Color(0xFF352D47), outlineVariant = Color(0xFF2E2840), ink = Color(0xFFF6F3FB),
            inkSoft = Color(0xFFB3AAC6), primary = Color(0xFFB9A2F0), onPrimary = Color(0xFF120F1A),
            accent = Color(0xFFB9A2F0), onAccent = Color(0xFF120F1A), accentContainer = Color(0xFF272135),
            accentSubtle = Color(0xFF2E2840)
        )
    );

    fun tones(dark: Boolean): PaletteTones = if (dark) this.dark else light

    fun colorScheme(dark: Boolean): ColorScheme {
        val t = tones(dark)
        return if (dark) darkColorScheme(
            primary = t.primary, onPrimary = t.onPrimary,
            primaryContainer = t.accentContainer, onPrimaryContainer = t.ink,
            secondary = t.accent, onSecondary = t.onAccent,
            secondaryContainer = t.accentSubtle, onSecondaryContainer = t.ink,
            tertiary = t.accent, onTertiary = t.onAccent,
            background = t.background, onBackground = t.ink,
            surface = t.surface, onSurface = t.ink,
            surfaceVariant = t.surfaceVariant, onSurfaceVariant = t.inkSoft,
            outline = t.outline, outlineVariant = t.outlineVariant
        ) else lightColorScheme(
            primary = t.primary, onPrimary = t.onPrimary,
            primaryContainer = t.accentContainer, onPrimaryContainer = t.ink,
            secondary = t.accent, onSecondary = t.onAccent,
            secondaryContainer = t.accentSubtle, onSecondaryContainer = t.ink,
            tertiary = t.accent, onTertiary = t.onAccent,
            background = t.background, onBackground = t.ink,
            surface = t.surface, onSurface = t.ink,
            surfaceVariant = t.surfaceVariant, onSurfaceVariant = t.inkSoft,
            outline = t.outline, outlineVariant = t.outlineVariant
        )
    }

    companion object {
        fun fromId(id: String?): AccentPalette = entries.firstOrNull { it.id == id } ?: CALM
    }
}
