package uz.toshmatov.focus.core.design.icon

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Groups shown as tabs in the habit icon picker (order = tab order). */
enum class HabitIconCategory { HEALTH, MIND, LEARNING, SPORT, HOME, CREATIVE, SOCIAL, FAITH, WORK }

/**
 * Soft tonal colour families for habit badges. Muted to sit next to the calm organic palette
 * (see theme/Color.kt): light = pastel container + deep glyph, dark = deep desaturated container + bright glyph.
 * Every glyph/container pair keeps >= 4.5:1 contrast.
 */
enum class HabitTone(
    val lightContainer: Color,
    val lightContent: Color,
    val darkContainer: Color,
    val darkContent: Color
) {
    SAGE(Color(0xFFE3ECE3), Color(0xFF3F5E4A), Color(0xFF22332B), Color(0xFFA9C7B2)),
    MINT(Color(0xFFDDF0E3), Color(0xFF236F46), Color(0xFF173A28), Color(0xFF6FD39A)),
    TEAL(Color(0xFFD9EEEC), Color(0xFF1F6B66), Color(0xFF15383A), Color(0xFF6CCBC2)),
    SKY(Color(0xFFDDEAF4), Color(0xFF2F6589), Color(0xFF1A3144), Color(0xFF8DBEE3)),
    LAVENDER(Color(0xFFE8E4F3), Color(0xFF5B4E8C), Color(0xFF2B2843), Color(0xFFB7AAE8)),
    ROSE(Color(0xFFF6E1E4), Color(0xFF9A3F55), Color(0xFF3F2229), Color(0xFFEFA3B4)),
    CORAL(Color(0xFFF8E3D9), Color(0xFFA14B2A), Color(0xFF432719), Color(0xFFF2A585)),
    AMBER(Color(0xFFF6EBD3), Color(0xFF85570D), Color(0xFF3E3012), Color(0xFFE8C06A)),
    OLIVE(Color(0xFFE9ECD6), Color(0xFF5B6322), Color(0xFF31341A), Color(0xFFC6CF80));
}

/** Badge fill for the current theme (dark detected from the background luminance). */
@Composable
@ReadOnlyComposable
fun HabitTone.container(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) darkContainer else lightContainer

/** Glyph colour for the current theme. */
@Composable
@ReadOnlyComposable
fun HabitTone.content(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) darkContent else lightContent

/**
 * One selectable habit icon. [id] is what gets persisted in HabitItem.iconType.
 * [vector] is built on first access and cached, so listing all icons stays cheap.
 */
class HabitIcon internal constructor(
    val id: String,
    val category: HabitIconCategory,
    val tone: HabitTone,
    private val strokes: List<String>,
    private val fills: List<String>
) {
    val vector: ImageVector by lazy { build() }

    /** Raw SVG path data on the 24-unit grid, for renderers outside Compose (Android home widget bitmaps). */
    val strokePaths: List<String> get() = strokes
    val fillPaths: List<String> get() = fills

    private fun build(): ImageVector = ImageVector.Builder(
        name = "Habit_$id",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        strokes.forEach { data ->
            addPath(
                pathData = PathParser().parsePathString(data).toNodes(),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        fills.forEach { data ->
            addPath(
                pathData = PathParser().parsePathString(data).toNodes(),
                fill = SolidColor(Color.Black)
            )
        }
    }.build()

    override fun equals(other: Any?): Boolean = other is HabitIcon && other.id == id
    override fun hashCode(): Int = id.hashCode()
    override fun toString(): String = "HabitIcon($id)"

    private companion object {
        const val STROKE = 1.75f
    }
}

/**
 * Habit icon catalogue: one outline family (24dp grid, 1.75 stroke, round caps), grouped by category.
 * [resolve] is pure (no Compose) and never fails: legacy ids, emoji and unknown values all map to an icon,
 * so habits saved by older versions keep rendering.
 */
object HabitIcons {

    private fun spec(
        id: String,
        category: HabitIconCategory,
        tone: HabitTone,
        strokes: List<String>,
        fills: List<String> = emptyList()
    ) = HabitIcon(id, category, tone, strokes, fills)

    val all: List<HabitIcon> = listOf(
        // HEALTH
        spec("water", HabitIconCategory.HEALTH, HabitTone.SKY, listOf("M6 4h12l-1.5 15.2a2 2 0 0 1-2 1.8h-5a2 2 0 0 1-2-1.8z", "M6.7 10.5c1.8-1 3.5-1 5.3 0s3.5 1 5.3 0")),
        spec("run", HabitIconCategory.HEALTH, HabitTone.CORAL, listOf("M4 17l5 1 .75-1.5", "M15 21v-4l-4-3 1-6", "M7 12V9l5-1 3 3 3 1"), fills = listOf("M11.9 4a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z")),
        spec("sleep", HabitIconCategory.HEALTH, HabitTone.LAVENDER, listOf("M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9z", "M16 3h4l-4 4h4")),
        spec("vitamin", HabitIconCategory.HEALTH, HabitTone.MINT, listOf("M10.5 20.5l10-10a4.95 4.95 0 1 0-7-7l-10 10a4.95 4.95 0 1 0 7 7z", "M8.5 8.5l7 7")),
        spec("heart", HabitIconCategory.HEALTH, HabitTone.ROSE, listOf("M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7z")),
        spec("heart_pulse", HabitIconCategory.HEALTH, HabitTone.ROSE, listOf("M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7z", "M3.22 12H9.5l.5-1 2 4.5 2-7 1.5 3.5h5.27")),
        spec("apple", HabitIconCategory.HEALTH, HabitTone.CORAL, listOf("M12 20.94c1.5 0 2.75 1.06 4 1.06 3 0 6-8 6-12.22A4.91 4.91 0 0 0 17 5c-2.22 0-4 1.44-5 2-1-.56-2.78-2-5-2a4.9 4.9 0 0 0-5 4.78C2 14 5 22 8 22c1.25 0 2.5-1.06 4-1.06z", "M10 2c1 .5 2 2 2 5")),
        spec("steps", HabitIconCategory.HEALTH, HabitTone.OLIVE, listOf("M4 16v-2.38C4 11.5 2.97 10.5 3 8c.03-2.72 1.49-6 4.5-6C9.37 2 10 3.8 10 5.5c0 3.11-2 5.66-2 8.68V16a2 2 0 1 1-4 0z", "M20 20v-2.38c0-2.12 1.03-3.12 1-5.62-.03-2.72-1.49-6-4.5-6C14.63 6 14 7.8 14 9.5c0 3.11 2 5.66 2 8.68V20a2 2 0 1 0 4 0z", "M16 17h4", "M4 13h4")),
        spec("tooth", HabitIconCategory.HEALTH, HabitTone.SKY, listOf("M7.5 3C5 3 3.5 5 3.5 7.5c0 2 .8 3.2 1.3 4.8.6 2 .8 4.4 1.5 6.6.4 1.3 1 2.1 1.8 2.1 1.4 0 1.5-2.5 2.1-4.3.3-1 .9-1.7 1.8-1.7s1.5.7 1.8 1.7c.6 1.8.7 4.3 2.1 4.3.8 0 1.4-.8 1.8-2.1.7-2.2.9-4.6 1.5-6.6.5-1.6 1.3-2.8 1.3-4.8C20.5 5 19 3 16.5 3c-1.9 0-2.9 1-4.5 1S9.4 3 7.5 3z")),
        spec("no_smoking", HabitIconCategory.HEALTH, HabitTone.SAGE, listOf("M12 12H3a1 1 0 0 0-1 1v2a1 1 0 0 0 1 1h13", "M18 8c0-2.5-2-2.5-2-5", "M2 2l20 20", "M21 12a1 1 0 0 1 1 1v2a1 1 0 0 1-.5.87", "M22 8c0-2.5-2-2.5-2-5", "M7 12v4")),
        // MIND
        spec("meditation", HabitIconCategory.MIND, HabitTone.LAVENDER, listOf("M12 8.5v5", "M6.5 11l3 2.5h5l3-2.5", "M5 19.5c2.2-1.5 4.5-2.2 7-2.2s4.8.7 7 2.2", "M9 16.8l3-3.3 3 3.3"), fills = listOf("M10 5a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z")),
        spec("lotus", HabitIconCategory.MIND, HabitTone.ROSE, listOf("M12 20c-2.5-2-3.6-4.5-3.6-7S9.8 7.6 12 5.5c2.2 2.1 3.6 5 3.6 7.5s-1.1 5-3.6 7z", "M12 20c-4.6 0-8-2.4-9.2-6.2 2.2-.4 4.2 0 5.8 1", "M12 20c4.6 0 8-2.4 9.2-6.2-2.2-.4-4.2 0-5.8 1")),
        spec("journal", HabitIconCategory.MIND, HabitTone.AMBER, listOf("M6 3h11a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6z", "M9.5 3v18", "M13 8h3", "M13 12h3", "M4 7h3.5", "M4 12h3.5", "M4 17h3.5")),
        spec("breathe", HabitIconCategory.MIND, HabitTone.TEAL, listOf("M17.7 7.7a2.5 2.5 0 1 1 1.8 4.3H2", "M9.6 4.6A2 2 0 1 1 11 8H2", "M12.6 19.4A2 2 0 1 0 14 16H2")),
        spec("sunrise", HabitIconCategory.MIND, HabitTone.AMBER, listOf("M12 2v7", "M4.93 10.93l1.41 1.41", "M2 18h2", "M20 18h2", "M19.07 10.93l-1.41 1.41", "M22 22H2", "M8.5 5.5L12 2l3.5 3.5", "M16 18a4 4 0 0 0-8 0")),
        spec("digital_detox", HabitIconCategory.MIND, HabitTone.SAGE, listOf("M7 4.5A1.5 1.5 0 0 1 8.5 3h7A1.5 1.5 0 0 1 17 4.5v15a1.5 1.5 0 0 1-1.5 1.5h-7A1.5 1.5 0 0 1 7 19.5z", "M11 17.5h2", "M3 3l18 18")),
        spec("sparkle", HabitIconCategory.MIND, HabitTone.AMBER, listOf("M9.94 15.5A2 2 0 0 0 8.5 14.06l-6.13-1.58a.5.5 0 0 1 0-.96L8.5 9.94A2 2 0 0 0 9.94 8.5l1.58-6.14a.5.5 0 0 1 .96 0L14.06 8.5A2 2 0 0 0 15.5 9.94l6.14 1.58a.5.5 0 0 1 0 .96L15.5 14.06a2 2 0 0 0-1.44 1.44l-1.58 6.14a.5.5 0 0 1-.96 0z", "M20 3v4", "M22 5h-4", "M4 17v2", "M5 18H3")),
        spec("smile", HabitIconCategory.MIND, HabitTone.MINT, listOf("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M8 14s1.5 2 4 2 4-2 4-2"), fills = listOf("M7.9 9.5a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z", "M13.9 9.5a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z")),
        // LEARNING
        spec("book", HabitIconCategory.LEARNING, HabitTone.TEAL, listOf("M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z", "M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z")),
        spec("globe", HabitIconCategory.LEARNING, HabitTone.SKY, listOf("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20", "M2 12h20")),
        spec("language", HabitIconCategory.LEARNING, HabitTone.LAVENDER, listOf("M5 8l6 6", "M4 14l6-6 2-3", "M2 5h12", "M7 2h1", "M22 22l-5-10-5 10", "M14 18h6")),
        spec("code", HabitIconCategory.LEARNING, HabitTone.SAGE, listOf("M18 16l4-4-4-4", "M6 8l-4 4 4 4", "M14.5 4l-5 16")),
        spec("write", HabitIconCategory.LEARNING, HabitTone.AMBER, listOf("M12 20h9", "M16.4 3.6a2.1 2.1 0 1 1 3 3L7 19l-4 1 1-4z")),
        spec("graduation", HabitIconCategory.LEARNING, HabitTone.TEAL, listOf("M21.42 10.92a1 1 0 0 0-.02-1.84L12.83 5.18a2 2 0 0 0-1.66 0L2.6 9.08a1 1 0 0 0 0 1.83l8.57 3.91a2 2 0 0 0 1.66 0z", "M22 10v6", "M6 12.5V16a6 3 0 0 0 12 0v-3.5")),
        spec("lightbulb", HabitIconCategory.LEARNING, HabitTone.AMBER, listOf("M15 14c.2-1 .7-1.7 1.5-2.5 1-.9 1.5-2.2 1.5-3.5A6 6 0 0 0 6 8c0 1 .2 2.2 1.5 3.5.7.7 1.3 1.5 1.5 2.5", "M9 18h6", "M10 22h4")),
        spec("brain", HabitIconCategory.LEARNING, HabitTone.ROSE, listOf("M12 5a3 3 0 1 0-5.997.125 4 4 0 0 0-2.526 5.77 4 4 0 0 0 .556 6.588A4 4 0 1 0 12 18z", "M12 5a3 3 0 1 1 5.997.125 4 4 0 0 1 2.526 5.77 4 4 0 0 1-.556 6.588A4 4 0 1 1 12 18z", "M15 13a4.5 4.5 0 0 1-3-4 4.5 4.5 0 0 1-3 4", "M17.6 6.5a3 3 0 0 0 .4-1.375", "M6 5.125A3 3 0 0 0 6.4 6.5", "M3.48 10.9a4 4 0 0 1 .58-.4", "M19.94 10.5a4 4 0 0 1 .58.4", "M6 18a4 4 0 0 1-1.97-.52", "M19.97 17.48A4 4 0 0 1 18 18")),
        spec("headphones", HabitIconCategory.LEARNING, HabitTone.LAVENDER, listOf("M3 14h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a9 9 0 0 1 18 0v7a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3")),
        // SPORT
        spec("dumbbell", HabitIconCategory.SPORT, HabitTone.CORAL, listOf("M8 12h8", "M5 8.5a1.5 1.5 0 0 1 3 0v7a1.5 1.5 0 0 1-3 0z", "M16 8.5a1.5 1.5 0 0 1 3 0v7a1.5 1.5 0 0 1-3 0z", "M2.5 10v4", "M21.5 10v4", "M2.5 12H5", "M19 12h2.5")),
        spec("bicycle", HabitIconCategory.SPORT, HabitTone.MINT, listOf("M15 17.5a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0z", "M2 17.5a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0z", "M12 17.5V14l-3-3 4-3 2 3h2"), fills = listOf("M13.6 5a1.4 1.4 0 1 0 2.8 0a1.4 1.4 0 1 0 -2.8 0z")),
        spec("swim", HabitIconCategory.SPORT, HabitTone.SKY, listOf("M6 11l4-2 3.5 3-1.5 2", "M3 16.75a2.4 2.4 0 0 0 1 .25 2.4 2.4 0 0 0 2-1 2.4 2.4 0 0 1 2-1 2.4 2.4 0 0 1 2 1 2.4 2.4 0 0 0 2 1 2.4 2.4 0 0 0 2-1 2.4 2.4 0 0 1 2-1 2.4 2.4 0 0 1 2 1 2.4 2.4 0 0 0 2 1 2.4 2.4 0 0 0 1-.25"), fills = listOf("M14.9 9a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z")),
        spec("yoga", HabitIconCategory.SPORT, HabitTone.LAVENDER, listOf("M4 20h4l1.5-3", "M17 20l-1-5h-5l1-7", "M4 10l4-1 4-1 4 1.5 4 1.5"), fills = listOf("M10.4 4a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z")),
        spec("ball", HabitIconCategory.SPORT, HabitTone.OLIVE, listOf("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M12 7.5l4.3 3.1-1.6 5H9.3l-1.6-5z", "M12 7.5V2", "M16.3 10.6l5.2-1.7", "M14.7 15.6l3.2 4.4", "M9.3 15.6l-3.2 4.4", "M7.7 10.6L2.5 8.9")),
        spec("jump_rope", HabitIconCategory.SPORT, HabitTone.CORAL, listOf("M4.5 3.5a1.5 1.5 0 0 1 3 0v5a1.5 1.5 0 0 1-3 0z", "M16.5 3.5a1.5 1.5 0 0 1 3 0v5a1.5 1.5 0 0 1-3 0z", "M6 10c0 7 2.5 11 6 11s6-4 6-11")),
        spec("mountain", HabitIconCategory.SPORT, HabitTone.OLIVE, listOf("M8 3l4 8 5-5 5 15H2z", "M4.14 15.08c2.62-1.57 5.24-1.43 7.86.42 2.74 1.94 5.49 2 8.23.19")),
        spec("walk", HabitIconCategory.SPORT, HabitTone.MINT, listOf("M7 21l3-4", "M16 21l-2-4-3-3 1-6", "M6 12l2-3 4-1 3 3 3 1"), fills = listOf("M11.9 4a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z")),
        // HOME
        spec("clean", HabitIconCategory.HOME, HabitTone.TEAL, listOf("M19.5 2.5l-6 7.5", "M9.6 8.6l5.6 4-3.4 6.6a2 2 0 0 1-2.6.9L3 17.6z", "M5.8 13.4l2.8 2", "M8.4 18.6l1.3-2.6", "M5.6 17.9l1.5-2.4")),
        spec("cooking", HabitIconCategory.HOME, HabitTone.CORAL, listOf("M2 12h20", "M20 12v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8", "M4 8l16-4", "M8.86 6.78l-.45-1.81a2 2 0 0 1 1.45-2.43l1.94-.48a2 2 0 0 1 2.43 1.46l.45 1.8")),
        spec("plant", HabitIconCategory.HOME, HabitTone.MINT, listOf("M7 20h10", "M10 20c5.5-2.5.8-6.4 3-10", "M9.5 9.4c1.1.8 1.8 2.2 2.3 3.7-2 .4-3.5.4-4.8-.3-1.2-.6-2.3-1.9-3-4.2 2.8-.5 4.4 0 5.5.8z", "M14.1 6a7 7 0 0 0-1.1 4c1.9-.1 3.3-.6 4.3-1.4 1-1 1.6-2.3 1.7-4.6-2.7.1-4 1-4.9 2z")),
        spec("piggy_bank", HabitIconCategory.HOME, HabitTone.ROSE, listOf("M19 5c-1.5 0-2.8 1.4-3 2-3.5-1.5-11-.3-11 5 0 1.8 0 3 2 4.5V20h4v-2h3v2h4v-4c1-.5 1.7-1 2-2h2v-4h-2c0-1-.5-1.5-1-2V5z", "M2 9v1c0 1.1.9 2 2 2h1"), fills = listOf("M15 11a1 1 0 1 0 2 0a1 1 0 1 0 -2 0z")),
        spec("coins", HabitIconCategory.HOME, HabitTone.AMBER, listOf("M2 8a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z", "M18.09 10.37A6 6 0 1 1 10.34 18", "M7 6h1v4", "M16.71 13.88l.7.71-2.82 2.82")),
        spec("laundry", HabitIconCategory.HOME, HabitTone.SKY, listOf("M5 2.5h14A1.5 1.5 0 0 1 20.5 4v16a1.5 1.5 0 0 1-1.5 1.5H5A1.5 1.5 0 0 1 3.5 20V4A1.5 1.5 0 0 1 5 2.5z", "M3.5 7h17", "M7.5 14a4.5 4.5 0 1 0 9 0a4.5 4.5 0 1 0 -9 0z", "M9.2 14.6c.9-.8 1.9-.8 2.8 0s1.9.8 2.8 0"), fills = listOf("M6.1 4.75a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0z", "M9.1 4.75a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0z")),
        spec("cart", HabitIconCategory.HOME, HabitTone.TEAL, listOf("M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"), fills = listOf("M6.5 20.5a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0 -3 0z", "M16.5 20.5a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0 -3 0z")),
        spec("bed", HabitIconCategory.HOME, HabitTone.LAVENDER, listOf("M2 4v16", "M2 8h18a2 2 0 0 1 2 2v10", "M2 17h20", "M6 8v9")),
        spec("home", HabitIconCategory.HOME, HabitTone.SAGE, listOf("M3 10.5L12 3l9 7.5", "M5 9v10a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V9", "M9.5 21v-6h5v6")),
        // CREATIVE
        spec("music", HabitIconCategory.CREATIVE, HabitTone.LAVENDER, listOf("M9 18V5l12-2v13", "M3 18a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", "M15 16a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")),
        spec("guitar", HabitIconCategory.CREATIVE, HabitTone.CORAL, listOf("M11.9 10.1c-1.6-1.6-4.2-1.2-5.2.7-.4.8-1.1 1.2-1.9 1.4-1.9.5-2.6 2.9-1.2 4.3l3.9 3.9c1.4 1.4 3.8.7 4.3-1.2.2-.8.6-1.5 1.4-1.9 1.9-1 2.3-3.6.7-5.2z", "M12 12l6.5-6.5", "M17 4l3 3", "M18.5 2.5l3 3"), fills = listOf("M7.7 15a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0z")),
        spec("palette", HabitIconCategory.CREATIVE, HabitTone.ROSE, listOf("M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.93 0 1.65-.75 1.65-1.69 0-.44-.18-.84-.44-1.13-.29-.29-.44-.65-.44-1.12a1.64 1.64 0 0 1 1.67-1.67h2c3.05 0 5.55-2.5 5.55-5.55C21.97 6.01 17.46 2 12 2z"), fills = listOf("M12.4 6.5a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z", "M16.4 10.5a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z", "M7.4 7.5a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z", "M5.4 12.5a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0z")),
        spec("camera", HabitIconCategory.CREATIVE, HabitTone.SKY, listOf("M14.5 4h-5L7 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-3z", "M8.5 13a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0z")),
        spec("brush", HabitIconCategory.CREATIVE, HabitTone.AMBER, listOf("M9.06 11.9l8.07-8.06a2.85 2.85 0 1 1 4.03 4.03l-8.06 8.08", "M7.07 14.94c-1.66 0-3 1.35-3 3.02 0 1.33-2.5 1.52-2 2.02 1.08 1.1 2.49 2.02 4 2.02 2.2 0 4-1.8 4-4.04a3.01 3.01 0 0 0-3-3.02z")),
        spec("mic", HabitIconCategory.CREATIVE, HabitTone.TEAL, listOf("M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3z", "M19 10v2a7 7 0 0 1-14 0v-2", "M12 19v3")),
        spec("pencil", HabitIconCategory.CREATIVE, HabitTone.OLIVE, listOf("M21.17 6.81a1 1 0 0 0-3.99-3.99L3.84 16.17a2 2 0 0 0-.5.83l-1.32 4.35a.5.5 0 0 0 .62.62l4.35-1.32a2 2 0 0 0 .83-.5z", "M15 5l4 4")),
        // SOCIAL
        spec("call", HabitIconCategory.SOCIAL, HabitTone.MINT, listOf("M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z")),
        spec("family", HabitIconCategory.SOCIAL, HabitTone.ROSE, listOf("M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2", "M5 7a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", "M22 21v-2a4 4 0 0 0-3-3.87", "M16 3.13a4 4 0 0 1 0 7.75")),
        spec("gift", HabitIconCategory.SOCIAL, HabitTone.CORAL, listOf("M4 8h16a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V9a1 1 0 0 1 1-1z", "M12 8v13", "M19 12v7a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-7", "M7.5 8a2.5 2.5 0 0 1 0-5A4.8 8 0 0 1 12 8a4.8 8 0 0 1 4.5-5 2.5 2.5 0 0 1 0 5")),
        spec("chat", HabitIconCategory.SOCIAL, HabitTone.SKY, listOf("M7.9 20A9 9 0 1 0 4 16.1L2 22z")),
        spec("kindness", HabitIconCategory.SOCIAL, HabitTone.ROSE, listOf("M11 14h2a2 2 0 1 0 0-4h-3c-.6 0-1.1.2-1.4.6L3 16", "M7 20l1.6-1.4c.3-.4.8-.6 1.4-.6h4c1.1 0 2.1-.4 2.8-1.2l4.6-4.4a2 2 0 0 0-2.75-2.91l-4.2 3.9", "M2 15l6 6", "M19.5 8.5c.7-.7 1.5-1.6 1.5-2.7A2.73 2.73 0 0 0 16 4a2.78 2.78 0 0 0-5 1.8c0 1.2.8 2 1.5 2.8L16 12z")),
        spec("pet", HabitIconCategory.SOCIAL, HabitTone.AMBER, listOf("M9 10a5 5 0 0 1 5 5v3.5a3.5 3.5 0 0 1-6.84 1.05Q6.52 17.48 4.46 16.84A3.5 3.5 0 0 1 5.5 10z"), fills = listOf("M9 4a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M16 8a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", "M18 16a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z")),
        // FAITH
        spec("tasbeh", HabitIconCategory.FAITH, HabitTone.TEAL, listOf("M12 15.5v2.5", "M10.2 21.5l1.8-3.5 1.8 3.5"), fills = listOf("M7.75 14.2a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M5.39 11.69a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M4.79 8.3a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M6.15 5.14a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M9.03 3.25a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M12.47 3.25a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M15.35 5.14a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M16.71 8.3a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M16.11 11.69a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M13.75 14.2a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z", "M10.75 15.4a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0z")),
        spec("moon_star", HabitIconCategory.FAITH, HabitTone.AMBER, listOf("M13.5 3a9 9 0 1 0 7.5 13.5 7 7 0 0 1-7.5-13.5z"), fills = listOf("M17.5 5.5l.7 1.6 1.6.7-1.6.7-.7 1.6-.7-1.6-1.6-.7 1.6-.7z")),
        spec("mosque", HabitIconCategory.FAITH, HabitTone.SAGE, listOf("M6.5 14.5c0-3 2.4-4.6 5.5-7 3.1 2.4 5.5 4 5.5 7", "M2 21h20", "M6.5 14.5V21", "M17.5 14.5V21", "M10 21v-2.5a2 2 0 0 1 4 0V21", "M12 7.5V5", "M3 21v-9l1-2 1 2v9", "M19 21v-9l1-2 1 2v9"), fills = listOf("M11 3.6a1 1 0 1 0 2 0a1 1 0 1 0 -2 0z")),
        spec("quran", HabitIconCategory.FAITH, HabitTone.TEAL, listOf("M12 6.5c-2-1.5-5-2-8-1.5v10.5c3-.5 6 0 8 1.5 2-1.5 5-2 8-1.5V5c-3-.5-6 0-8 1.5z", "M12 6.5V17", "M5 21l14-4", "M19 21L5 17")),
        spec("kaaba", HabitIconCategory.FAITH, HabitTone.OLIVE, listOf("M4 7l8-4 8 4v10l-8 4-8-4z", "M4 7l8 4 8-4", "M12 11v10", "M4 10.5l8 4 8-4")),
        spec("lantern", HabitIconCategory.FAITH, HabitTone.AMBER, listOf("M12 2v2", "M9.5 6.5h5L14 4h-4z", "M8.5 6.5h7l1.5 4-1.5 7h-7L7 10.5z", "M7 10.5h10", "M9.5 17.5l.8 3h3.4l.8-3"), fills = listOf("M12 12.2c-.9.9-1 2.2 0 3 1-.8.9-2.1 0-3z")),
        spec("charity", HabitIconCategory.FAITH, HabitTone.MINT, listOf("M12 6a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0z", "M2 14h3l4-1.5h3.5a1.5 1.5 0 0 1 0 3H9.5", "M12.5 15.5H16l3.6-3a1.5 1.5 0 0 1 2.1 2.1l-4.3 4.2a2 2 0 0 1-1.4.7H5l-3-.5")),
        // WORK
        spec("laptop", HabitIconCategory.WORK, HabitTone.SAGE, listOf("M20 16V7a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v9m16 0H4m16 0l1.28 2.55a1 1 0 0 1-.9 1.45H3.62a1 1 0 0 1-.9-1.45L4 16")),
        spec("target", HabitIconCategory.WORK, HabitTone.CORAL, listOf("M2 12a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z", "M6 12a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z"), fills = listOf("M9.8 12a2.2 2.2 0 1 0 4.4 0a2.2 2.2 0 1 0 -4.4 0z")),
        spec("calendar", HabitIconCategory.WORK, HabitTone.TEAL, listOf("M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", "M16 2v4", "M8 2v4", "M3 10h18", "M9 15.5l2 2 4-4")),
        spec("checklist", HabitIconCategory.WORK, HabitTone.MINT, listOf("M11 6h10", "M11 12h10", "M11 18h10", "M3 6l1.5 1.5L7 5", "M3 12l1.5 1.5L7 11", "M3 18l1.5 1.5L7 17")),
        spec("timer", HabitIconCategory.WORK, HabitTone.SAGE, listOf("M12 21a8 8 0 1 0 0-16 8 8 0 0 0 0 16z", "M12 9v4l2.5 2.5", "M10 2h4")),
        spec("mail", HabitIconCategory.WORK, HabitTone.SKY, listOf("M4 5h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z", "M22 7l-10 6L2 7")),
        spec("briefcase", HabitIconCategory.WORK, HabitTone.OLIVE, listOf("M16 20V4a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16", "M4 6h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z")),
        spec("chart", HabitIconCategory.WORK, HabitTone.LAVENDER, listOf("M3 3v18h18", "M7 14l4-4 3 3 6-6", "M16 7h4v4")),
    )

    private val byId: Map<String, HabitIcon> = all.associateBy { it.id }

    val byCategory: Map<HabitIconCategory, List<HabitIcon>> =
        HabitIconCategory.entries.associateWith { cat -> all.filter { it.category == cat } }

    /** Fallback for blank / unknown values (also the legacy "sparkle" id). */
    val Default: HabitIcon = byId.getValue("sparkle")

    /** Older builds stored a few other ids / emoji; map them onto the catalogue. */
    private val aliases: Map<String, String> = mapOf(
        // legacy / synonyms
        "reading" to "book", "read" to "book", "study" to "graduation", "programming" to "code",
        "heart_rate" to "heart_pulse", "health" to "heart", "meditate" to "meditation", "yoga_pose" to "yoga",
        "gym" to "dumbbell", "workout" to "dumbbell", "bike" to "bicycle", "swimming" to "swim",
        "running" to "run", "sleeping" to "sleep", "money" to "coins", "savings" to "piggy_bank",
        "prayer" to "tasbeh", "namaz" to "mosque", "dua" to "moon_star", "phone" to "call", "friends" to "family",
        // emoji
        "📚" to "book", "📖" to "book", "💻" to "code", "🌍" to "globe", "🌎" to "globe", "🌏" to "globe",
        "❤️" to "heart", "❤" to "heart", "✨" to "sparkle", "⭐" to "sparkle", "🏃" to "run", "🏃‍♂️" to "run",
        "💧" to "water", "🥤" to "water", "🧘" to "meditation", "🧘‍♂️" to "meditation", "😴" to "sleep",
        "💊" to "vitamin", "🍎" to "apple", "🦷" to "tooth", "🏋️" to "dumbbell", "🏋" to "dumbbell",
        "🚴" to "bicycle", "🏊" to "swim", "⚽" to "ball", "⛰️" to "mountain", "🚶" to "walk",
        "🧹" to "clean", "🍳" to "cooking", "🌱" to "plant", "🪴" to "plant", "💰" to "coins", "🐷" to "piggy_bank",
        "🛒" to "cart", "🎵" to "music", "🎶" to "music", "🎸" to "guitar", "🎨" to "palette", "📷" to "camera",
        "🎤" to "mic", "✏️" to "pencil", "📝" to "journal", "📞" to "call", "👨‍👩‍👧" to "family", "🎁" to "gift",
        "💬" to "chat", "🐾" to "pet", "📿" to "tasbeh", "🌙" to "moon_star", "🕌" to "mosque", "🕋" to "kaaba",
        "🎯" to "target", "📅" to "calendar", "✅" to "checklist", "⏱" to "timer", "⏱️" to "timer",
        "📧" to "mail", "💼" to "briefcase", "📈" to "chart", "💡" to "lightbulb", "🧠" to "brain", "🎧" to "headphones"
    )

    fun resolve(id: String?): HabitIcon {
        val key = id?.trim().orEmpty()
        if (key.isEmpty()) return Default
        byId[key]?.let { return it }
        val lower = key.lowercase()
        byId[lower]?.let { return it }
        val alias = aliases[key] ?: aliases[lower] ?: aliases[key.replace("️", "")]
        return alias?.let(byId::get) ?: Default
    }
}
