package uz.toshmatov.focus.core.design.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp

/**
 * Small, stable differences between two buildings of the same type: roof and wall colours, accent
 * colours, extra windows, a pennant, flower pots and a street lamp, and a mirrored layout.
 * [Default] is the original drawing, so screens that pass no look keep exactly their old picture.
 * Derive it with [fromSeed] from something that never changes (the session id), never from a random.
 */
@Immutable
data class BuildingLook(
    /** 0 = original roof, 1..4 = [RoofTints]. */
    val roof: Int = 0,
    /** 0 = original walls, 1..4 = [WallTints]. */
    val wall: Int = 0,
    /** 0..3: rotates awning colours, picks the dome glaze. */
    val accent: Int = 0,
    /** 0..2 extra windows (house, tea house); shifts the goods on bazaar counters. */
    val windows: Int = 0,
    /** 0 = no pennant, 1 = left, 2 = right. */
    val flag: Int = 0,
    /** Bit mask over the type's flower-pot spots (up to 6). */
    val flowers: Int = 0,
    /** 0 = no street lamp, 1 = left, 2 = right. */
    val lamp: Int = 0,
    val mirrored: Boolean = false
) {
    companion object {
        val Default = BuildingLook()

        fun fromSeed(seed: Int): BuildingLook {
            val r = SeededRandom(seed)
            val roof = r.nextInt(RoofTints.size + 1)
            val wall = r.nextInt(WallTints.size + 1)
            val accent = r.nextInt(4)
            val windows = r.nextInt(3)
            val flag = r.nextInt(4).let { if (it < 2) 0 else it - 1 }
            var mask = 0
            repeat(r.nextInt(4)) { mask = mask or (1 shl r.nextInt(6)) }
            val lamp = r.nextInt(3)
            return BuildingLook(roof, wall, accent, windows, flag, mask, lamp, mirrored = r.nextInt(2) == 1)
        }
    }
}

/** FNV-1a: the same number for the same text on every platform and every launch (unlike hashCode contracts). */
fun stableSeed(text: String): Int {
    var h = 0x811C9DC5.toInt()
    for (c in text) {
        h = h xor c.code
        h *= 0x01000193
    }
    return h
}

/** Tiny xorshift generator: deterministic across Android and iOS, no platform Random involved. */
class SeededRandom(seed: Int) {
    private var x = if (seed == 0) 0x2545F491 else seed

    fun nextInt(bound: Int): Int {
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        return (x ushr 1) % bound
    }

    /** -1..1 */
    fun nextSigned(): Float = nextInt(2001) / 1000f - 1f
}

private val RoofTints = listOf(
    Color(0xFFA8432F), // brick
    Color(0xFFC88A2E), // ochre
    Color(0xFF3E8C72), // green glaze
    Color(0xFF4D6E93)  // slate blue
)
private val WallTints = listOf(
    Color(0xFFF2C6B8), // rose lime-wash
    Color(0xFFFBF6EC), // white lime-wash
    Color(0xFFE9C98F), // sand
    Color(0xFFCFDCE3)  // pale blue
)
private val Lapis = Color(0xFF2D5BA6)
private val GreenGlaze = Color(0xFF3B9466)

/** The palette with this look's colours applied; [BuildingLook.Default] returns it unchanged. */
internal fun MahallaPalette.with(look: BuildingLook): MahallaPalette {
    if (look.roof == 0 && look.wall == 0 && look.accent == 0) return this
    val roofC = if (look.roof == 0) roof else lerp(roof, RoofTints[look.roof - 1], 0.85f)
    val trimC = if (look.roof == 0) roofTrim else lerp(roofC, Color.Black, 0.22f)
    val tint = if (look.wall == 0) null else WallTints[look.wall - 1]
    fun wallC(c: Color, k: Float) = if (tint == null) c else lerp(c, tint, k)
    val tents = listOf(tentA, tentB, tentC, tentD)
    fun tent(i: Int) = tents[(i + look.accent) % 4]
    val domeC = when (look.accent) {
        0 -> domeBlue
        1 -> lerp(domeBlue, tile, 0.85f)
        2 -> lerp(domeBlue, Lapis, 0.85f)
        else -> lerp(domeBlue, GreenGlaze, 0.85f)
    }
    return copy(
        roof = roofC, roofTrim = trimC,
        plaster = wallC(plaster, 0.42f), plasterShade = wallC(plasterShade, 0.3f),
        mud = wallC(mud, 0.38f), mudShade = wallC(mudShade, 0.26f),
        tentA = tent(0), tentB = tent(1), tentC = tent(2), tentD = tent(3),
        domeBlue = domeC, domeShade = if (look.accent == 0) domeShade else lerp(domeC, Color.Black, 0.22f)
    )
}

/** Where a building type has room for decor, in its 100 x 90 unit box. */
internal class DecorSpots(
    /** Ground line the pots and the lamp stand on. */
    val groundY: Float,
    /** Up to 6 x positions for flower pots, free of doors and stalls. */
    val flowerXs: List<Float>,
    /** Pennant pole feet (left, right), or null when the type carries no pennant. */
    val flagLeft: Offset?,
    val flagRight: Offset?
)

/** Pots, pennant and lamp drawn over the building (inside its build clip, so they rise with it). */
internal fun DrawScope.drawDecor(pal: MahallaPalette, look: BuildingLook, spots: DecorSpots, u: Float, glow: Float) {
    if (look == BuildingLook.Default) return
    val g = spots.groundY

    // Flower pots: clay pot, a round bush and a few blossoms.
    val blooms = listOf(pal.fruit, pal.blossom, pal.gold)
    spots.flowerXs.forEachIndexed { i, x ->
        if (look.flowers and (1 shl i) == 0) return@forEachIndexed
        drawPath(
            Path().apply {
                moveTo((x - 1.8f) * u, (g - 3f) * u); lineTo((x + 1.8f) * u, (g - 3f) * u)
                lineTo((x + 1.3f) * u, g * u); lineTo((x - 1.3f) * u, g * u); close()
            },
            pal.roofTrim
        )
        drawCircle(pal.leafDark, 2.4f * u, Offset(x * u, (g - 4.6f) * u))
        drawCircle(pal.leaf, 1.9f * u, Offset((x - 0.4f) * u, (g - 5f) * u))
        val c = blooms[(i + look.accent) % blooms.size]
        listOf(-1f to -5.6f, 0.9f to -4.4f, 0.2f to -6.6f).forEach { (dx, dy) ->
            drawCircle(c, 0.65f * u, Offset((x + dx) * u, (g + dy) * u))
        }
    }

    // Pennant on a thin pole.
    val foot = when (look.flag) { 1 -> spots.flagLeft; 2 -> spots.flagRight; else -> null }
    if (foot != null) {
        val top = foot.y - 13f
        drawLine(pal.woodDark, Offset(foot.x * u, foot.y * u), Offset(foot.x * u, top * u), 0.6f * u)
        val dir = if (foot.x < 50f) 1f else -1f
        drawPath(
            Path().apply {
                moveTo(foot.x * u, top * u)
                quadraticTo((foot.x + 4f * dir) * u, (top + 0.4f) * u, (foot.x + 7.5f * dir) * u, (top + 2.2f) * u)
                lineTo(foot.x * u, (top + 4.6f) * u)
                close()
            },
            listOf(pal.tentA, pal.tentC, pal.tentD, pal.gold)[look.accent]
        )
        drawCircle(pal.gold, 0.6f * u, Offset(foot.x * u, top * u))
    }

    // Street lamp at the edge of the plot; glows with the windows.
    if (look.lamp != 0) {
        val x = if (look.lamp == 1) 2.6f else 97.4f
        val top = g - 22f
        drawLine(pal.woodDark, Offset(x * u, g * u), Offset(x * u, top * u), 0.9f * u)
        drawLine(pal.woodDark, Offset((x - 1.4f) * u, g * u), Offset((x + 1.4f) * u, g * u), 1.1f * u)
        if (glow > 0f) {
            drawCircle(
                Brush.radialGradient(
                    listOf(pal.glow.copy(alpha = 0.5f * glow), Color.Transparent),
                    center = Offset(x * u, (top + 1.5f) * u), radius = 6f * u
                ),
                radius = 6f * u, center = Offset(x * u, (top + 1.5f) * u)
            )
        }
        drawRoundRect(
            lerp(pal.glassOff, pal.glow, glow),
            Offset((x - 1.4f) * u, top * u), Size(2.8f * u, 3.4f * u),
            CornerRadius(0.6f * u)
        )
        drawLine(pal.woodDark, Offset((x - 1.9f) * u, top * u), Offset((x + 1.9f) * u, top * u), 0.8f * u)
    }
}
