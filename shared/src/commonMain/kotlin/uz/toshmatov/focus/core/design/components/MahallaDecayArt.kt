package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import uz.toshmatov.focus.feature.mahalla.DecayLevel

/*
 * How a neglected mahalla looks. The level is read from a CompositionLocal so the five building drawers, the trees and
 * the map need no extra parameters: only the map provides it, every other place (plan sheet, cards) stays fresh.
 */

val LocalMahallaDecay = compositionLocalOf { DecayLevel.NONE }

private val DryLeaf = Color(0xFFD2B23F)
private val DryLeafDark = Color(0xFF9C7A2E)
private val DustTone = Color(0xFFB09C70)
private val WeedGreen = Color(0xFF6F7F3A)
private val WeedDry = Color(0xFFA8A05A)

/** Palette of a tree for decay [k] (0..1): leaves turn yellow, then dry. */
internal fun MahallaPalette.yellowed(k: Float): MahallaPalette =
    if (k <= 0f) this else copy(
        leaf = lerp(leaf, DryLeaf, 0.85f * k),
        leafDark = lerp(leafDark, DryLeafDark, 0.85f * k),
        fruit = lerp(fruit, DryLeafDark, 0.5f * k)
    )

/**
 * Colour grade of a run-down sprite: washed out, dimmer, a little dusty. At [k] >= 0.5 the grass also creeps up
 * around the base. Costs nothing at k = 0 (the modifier is not even added).
 */
internal fun Modifier.mahallaDecayed(k: Float, seed: Int): Modifier {
    if (k <= 0.001f) return this
    return drawWithContent {
        val sat = 1f - 0.72f * k
        val bright = 1f - 0.38f * k
        val tint = floatArrayOf(1f, 1f - 0.05f * k, 1f - 0.2f * k)
        val inv = 1f - sat
        val lr = 0.213f * inv
        val lg = 0.715f * inv
        val lb = 0.072f * inv
        fun row(scale: Float, self: Int) = floatArrayOf(
            (lr + if (self == 0) sat else 0f) * scale, (lg + if (self == 1) sat else 0f) * scale,
            (lb + if (self == 2) sat else 0f) * scale, 0f, 0f
        )
        val m = ColorMatrix(
            row(bright * tint[0], 0) + row(bright * tint[1], 1) + row(bright * tint[2], 2) +
                floatArrayOf(0f, 0f, 0f, 1f, 0f)
        )
        drawIntoCanvas { c ->
            c.saveLayer(Rect(Offset.Zero, size), Paint().apply { colorFilter = ColorFilter.colorMatrix(m) })
            drawContent()
            c.restore()
        }
        val weeds = ((k - 0.5f) * 2f).coerceIn(0f, 1f)
        if (weeds > 0f) drawWeeds(size.width / VIEW_W, weeds, seed)
    }
}

/** Tufts of wild grass along the foot of a building, in a 100-unit box ([u] px per unit). */
private fun DrawScope.drawWeeds(u: Float, amount: Float, seed: Int) {
    val r = SeededRandom(seed)
    val tufts = 9
    repeat(tufts) { i ->
        val x = 6f + (88f * (i + 0.5f) / tufts) + r.nextSigned() * 3f
        val baseY = 80.5f + r.nextSigned() * 1.4f
        val height = (4f + r.nextInt(6)) * (0.4f + 0.6f * amount)
        val blades = 3 + r.nextInt(2)
        repeat(blades) { b ->
            val lean = (b - (blades - 1) / 2f) * 2.2f + r.nextSigned()
            val col = if (b % 2 == 0) WeedGreen else WeedDry
            drawLine(
                col.copy(alpha = 0.55f + 0.4f * amount), Offset(x * u, baseY * u),
                Offset((x + lean) * u, (baseY - height) * u), strokeWidth = 1.3f * u, cap = StrokeCap.Round
            )
        }
    }
    // A few dry bushes on the walls' feet.
    repeat(3) {
        val x = 10f + r.nextInt(80)
        drawCircle(WeedGreen.copy(alpha = 0.45f * amount), 2.6f * u, Offset(x * u, 79.5f * u))
    }
}

/**
 * Screen-space weather over the map: a dusty haze when the mahalla is fading, drifting dust and hopping locusts
 * once it is overgrown. Pure draw layer, takes no input.
 */
@Composable
fun MahallaDecayAtmosphere(level: DecayLevel, modifier: Modifier = Modifier) {
    if (level == DecayLevel.NONE) return
    val overgrown = level == DecayLevel.OVERGROWN
    val phase = if (overgrown) {
        rememberInfiniteTransition(label = "decayAir").animateFloat(
            0f, 1f, infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart), label = "dust"
        )
    } else null
    val hop = if (overgrown) {
        rememberInfiniteTransition(label = "locust").animateFloat(
            0f, 1f, infiniteRepeatable(tween(5_200, easing = LinearEasing), RepeatMode.Restart), label = "hop"
        )
    } else null
    Canvas(modifier) {
        val d = density
        drawRect(DustTone.copy(alpha = if (overgrown) 0.16f else 0.09f))
        if (phase == null || hop == null) return@Canvas
        val t = phase.value
        val r = SeededRandom(7)
        repeat(28) { i ->
            val speed = 0.6f + r.nextInt(100) / 100f
            val x = (((r.nextInt(1000) / 1000f) + t * speed) % 1f) * size.width
            val y = size.height * (0.1f + r.nextInt(900) / 1000f) + sin((t * 6f * PI + i).toFloat()) * 6f * d
            drawCircle(DustTone.copy(alpha = 0.22f + 0.2f * (i % 3) / 3f), (1f + (i % 3) * 0.6f) * d, Offset(x, y))
        }
        // Locusts: slow drift across, little arcs up.
        val h = hop.value
        repeat(5) { i ->
            val lane = (i + 1) / 6f
            val x = (((i * 0.37f) + t * 2f) % 1f) * size.width
            val arc = abs(sin((h * 9f + i * 0.7f) * PI.toFloat()))
            val y = size.height * (0.28f + 0.5f * lane) - arc * 14f * d
            rotate(-18f, Offset(x, y)) {
                drawOval(Color(0xFF4F5A2A), Offset(x - 4f * d, y - 1.4f * d), Size(8f * d, 2.8f * d))
                drawLine(Color(0xFF4F5A2A), Offset(x - 1f * d, y), Offset(x - 4.5f * d, y + 3f * d), 1f * d)
                drawLine(Color(0xFF4F5A2A), Offset(x + 1f * d, y), Offset(x + 4.5f * d, y + 3f * d), 1f * d)
            }
        }
    }
}
