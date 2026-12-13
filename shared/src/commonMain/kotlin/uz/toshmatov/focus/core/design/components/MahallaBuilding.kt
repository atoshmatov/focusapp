package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import uz.toshmatov.focus.feature.mahalla.DecayLevel
import uz.toshmatov.focus.core.design.theme.AmberDark
import uz.toshmatov.focus.core.design.theme.Charcoal
import uz.toshmatov.focus.core.design.theme.FocusTheme
import uz.toshmatov.focus.core.design.theme.IvoryText
import uz.toshmatov.focus.core.design.theme.SupportiveBlue
import uz.toshmatov.focus.core.design.theme.WarningAmber
import kotlin.math.PI
import kotlin.math.sin

/*
 * Mahalla prototype: one focus session = one building. The drawing lives in a 100 x 90 unit
 * box (u = width / 100) so every shape scales with the component. All animated values are
 * State objects read only inside the Canvas draw lambda: they invalidate draw, never recompose.
 *
 * TeaHouse lives here; the other buildings (MahallaBuildingSet.kt) share the same palette and
 * the same build/hop/ambient engine ([BuildingScene]) and only supply their own drawing.
 */

internal const val VIEW_W = 100f
internal const val VIEW_H = 90f
internal const val BUILD_TOP = 13f    // chimney cap
internal const val BUILD_BOTTOM = 83f // under the platform
private const val BUILD_MS = 1400

internal data class MahallaPalette(
    val plaster: Color,
    val plasterShade: Color,
    val wood: Color,
    val woodDark: Color,
    val roof: Color,
    val roofTrim: Color,
    val clay: Color,
    val suzani: Color,
    val gold: Color,
    val wallEdge: Color,
    val eaveShadow: Color,
    val glassOff: Color,
    val glow: Color,
    val teapot: Color,
    val shadow: Color,
    val smoke: Color,
    val scaffold: Color,
    val crane: Color,
    // Added for the other mahalla buildings.
    val mud: Color,
    val mudShade: Color,
    val grass: Color,
    val leaf: Color,
    val leafDark: Color,
    val fruit: Color,
    val blossom: Color,
    val water: Color,
    val waterHi: Color,
    val tentA: Color,
    val tentB: Color,
    val tentC: Color,
    val tentD: Color,
    val bread: Color,
    val melon: Color,
    val domeBlue: Color,
    val domeShade: Color,
    val tile: Color
) {
    /** Same palette in one flat color, used for the "blueprint" silhouette of the unbuilt part. */
    fun solid(c: Color) = MahallaPalette(
        c, c, c, c, c, c, c, c, c, c, Color.Transparent, c, c, c, Color.Transparent, Color.Transparent, scaffold, crane,
        c, c, c, c, c, c, c, c, c, c, c, c, c, c, c, c, c, c
    )
}

@Composable
internal fun mahallaPalette(): MahallaPalette {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    return remember(dark, scheme.onSurfaceVariant) {
        if (dark) MahallaPalette(
            plaster = Color(0xFFE8DBC8), plasterShade = Color(0xFFC9B79F),
            wallEdge = Color(0xFF8F7A62), eaveShadow = Color(0xFF2A1A10).copy(alpha = 0.42f),
            wood = Color(0xFF9A6A48), woodDark = Color(0xFF4A2E1D),
            roof = Color(0xFFC96B45), roofTrim = Color(0xFF9E4F31),
            clay = Color(0xFFB8946F), suzani = Color(0xFFC4503A), gold = Color(0xFFE8B64C),
            glassOff = Color(0xFF34413B), glow = Color(0xFFFFCB75),
            teapot = Color(0xFF4F8FA3),
            shadow = Color.Black.copy(alpha = 0.35f), smoke = IvoryText.copy(alpha = 0.7f),
            scaffold = scheme.onSurfaceVariant.copy(alpha = 0.6f), crane = AmberDark,
            mud = Color(0xFFC9A57C), mudShade = Color(0xFFA98562),
            grass = Color(0xFF6E9450), leaf = Color(0xFF7FAA5E), leafDark = Color(0xFF5E8648),
            fruit = Color(0xFFD9503F), blossom = Color(0xFFF2C4CE),
            water = Color(0xFF4F9DB5), waterHi = Color(0xFFBFE6EE),
            tentA = Color(0xFFD65A48), tentB = Color(0xFFE8B64C), tentC = Color(0xFF45A59C), tentD = Color(0xFF5A82C4),
            bread = Color(0xFFDDA660), melon = Color(0xFF86B35F),
            domeBlue = Color(0xFF4A9CCB), domeShade = Color(0xFF357FAB), tile = Color(0xFF3FB0A6)
        ) else MahallaPalette(
            plaster = Color(0xFFF1DFC6), plasterShade = Color(0xFFDDC29E),
            wallEdge = Color(0xFFB98F63), eaveShadow = Color(0xFF5E3A24).copy(alpha = 0.22f),
            wood = Color(0xFF8A5A3B), woodDark = Color(0xFF5E3A24),
            roof = Color(0xFFC2653F), roofTrim = Color(0xFF9C4A2C),
            clay = Color(0xFFD5AE86), suzani = Color(0xFFB5432F), gold = Color(0xFFE3AE45),
            glassOff = Color(0xFF52625B), glow = Color(0xFFFFC66B),
            teapot = SupportiveBlue,
            shadow = Color.Black.copy(alpha = 0.11f), smoke = Charcoal.copy(alpha = 0.5f),
            scaffold = scheme.onSurfaceVariant.copy(alpha = 0.55f), crane = WarningAmber,
            mud = Color(0xFFD7B68C), mudShade = Color(0xFFBE9568),
            grass = Color(0xFF8DB36A), leaf = Color(0xFF6E9E4E), leafDark = Color(0xFF4F7C3A),
            fruit = Color(0xFFC63B3B), blossom = Color(0xFFF4C7D0),
            water = Color(0xFF63AFC6), waterHi = Color(0xFFE6F6FA),
            tentA = Color(0xFFCB4B3A), tentB = Color(0xFFE3AE45), tentC = Color(0xFF3F9A93), tentD = Color(0xFF4B72B8),
            bread = Color(0xFFD9A25B), melon = Color(0xFF7DAE5B),
            domeBlue = Color(0xFF2F8AB8), domeShade = Color(0xFF1F6C96), tile = Color(0xFF2FA39A)
        )
    }
}

/** Per-frame values handed to the building drawers (one reused instance, no allocation per frame). */
internal class BuildFrame {
    var u = 1f
    /** Eased build progress 0..1. */
    var p = 0f
    /** 0..1 fade-in of the "lived-in" state (lit windows etc). */
    var light = 0f
    /** 0..1 eased ping-pong; 0 while there is no ambient animation. */
    var flick = 0f
    /** -1..1 smooth ping-pong, exactly 0 while there is no ambient animation. */
    var sway = 0f
    /** 0..1 linear loop (3.6 s), 0 while there is no ambient animation. */
    var phase = 0f
}

/**
 * Shared build engine: eased build progress, blueprint of the unbuilt part, bottom-up reveal
 * with scaffold + crane + brick course (or a custom reveal when [bricklayer] is false), the
 * completion hop and an ambient loop that only exists once finished.
 *
 * @param blueprint draws the whole building flat-colored (the "still to come" ghost).
 * @param drawBuilt draws the finished building for the current [BuildFrame].
 * @param drawAmbient extra particles above the building (smoke, petals, sparkles); gets the
 *   frame and the current hop lift in px. Only called while the ambient loop runs.
 */
@Composable
internal fun BuildingScene(
    progress: Float,
    modifier: Modifier,
    contentDescription: String?,
    animateEntrance: Boolean,
    reduceMotion: Boolean,
    label: String,
    pal: MahallaPalette,
    buildTop: Float = BUILD_TOP,
    bricklayer: Boolean = true,
    blueprint: DrawScope.(u: Float) -> Unit,
    drawBuilt: DrawScope.(BuildFrame) -> Unit,
    drawAmbient: (DrawScope.(BuildFrame, lift: Float) -> Unit)? = null,
    /** Per-building decor ([drawDecor]) drawn right after [drawBuilt], inside the same build clip. */
    decor: (DrawScope.(BuildFrame) -> Unit)? = null
) {
    val target = progress.coerceIn(0f, 1f)
    val complete = target >= 0.999f

    val instant = !animateEntrance || reduceMotion
    val built = remember { Animatable(if (instant) target else 0f) }
    val scaffoldAlpha = remember { Animatable(if (instant && complete) 0f else 1f) }
    val hop = remember { Animatable(0f) }
    var settled by remember { mutableStateOf(instant && complete) }

    LaunchedEffect(target, reduceMotion) {
        if (reduceMotion) built.snapTo(target)
        else built.animateTo(target, tween(BUILD_MS, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(complete, reduceMotion) {
        if (!complete) {
            settled = false
            scaffoldAlpha.snapTo(1f)
            return@LaunchedEffect
        }
        if (reduceMotion) {
            scaffoldAlpha.snapTo(0f)
            settled = true
            return@LaunchedEffect
        }
        if (settled) return@LaunchedEffect
        snapshotFlow { built.value }.first { it >= 0.999f }
        launch { scaffoldAlpha.animateTo(0f, tween(420)) }
        hop.animateTo(1f, tween(150, easing = FastOutSlowInEasing))
        hop.animateTo(0f, spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow))
        settled = true
    }

    // Ambient life only exists once the building is finished, so idle sessions cost nothing.
    var smoke: State<Float>? = null
    var flicker: State<Float>? = null
    // A neglected mahalla: lamps out, no smoke (the colour grade itself is applied by MahallaBuilding).
    val lit = LocalMahallaDecay.current == DecayLevel.NONE
    if (settled && !reduceMotion && lit) {
        val t = rememberInfiniteTransition(label = label)
        smoke = t.animateFloat(
            0f, 1f, infiniteRepeatable(tween(3600, easing = LinearEasing)), label = "smoke"
        )
        flicker = t.animateFloat(
            0f, 1f,
            infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "flicker"
        )
    }
    val lightIn = remember { Animatable(if (settled && lit) 1f else 0f) }
    LaunchedEffect(settled, reduceMotion, lit) {
        val to = if (settled && lit) 1f else 0f
        if (reduceMotion) lightIn.snapTo(to) else lightIn.animateTo(to, tween(700))
    }

    val semanticsMod = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else Modifier
    val frame = remember { BuildFrame() }

    Canvas(modifier.aspectRatio(VIEW_W / VIEW_H).then(semanticsMod)) {
        val u = size.width / VIEW_W
        val p = built.value
        val light = lightIn.value
        val h = hop.value
        val lift = h.coerceAtLeast(0f) * 5f * u
        val squash = 1f + h.coerceAtMost(0f) * 0.18f
        val flickValue = flicker?.value
        frame.u = u
        frame.p = p
        frame.light = light
        frame.flick = flickValue ?: 0f
        frame.sway = if (flickValue != null) (flickValue - 0.5f) * 2f else 0f
        frame.phase = smoke?.value ?: 0f

        // Ground shadow stays put and shrinks a little while the building is in the air.
        val shadowScale = 1f - h.coerceAtLeast(0f) * 0.12f
        drawOval(
            pal.shadow,
            Offset((50f - 45f * shadowScale) * u, 80.6f * u),
            Size(90f * shadowScale * u, 5f * u)
        )

        // 1. Blueprint silhouette of the whole building (what is still to come).
        drawIntoCanvas { c ->
            c.saveLayer(Rect(Offset.Zero, size), Paint().apply { alpha = 0.16f })
            blueprint(u)
            c.restore()
        }

        // 2. The built part (clipped from the bottom up, or revealed by the drawer itself).
        val clipTop = (BUILD_BOTTOM - (BUILD_BOTTOM - buildTop) * p) * u
        translate(top = -lift) {
            scale(scaleX = 2f - squash, scaleY = squash, pivot = Offset(50f * u, BUILD_BOTTOM * u)) {
                if (bricklayer) {
                    clipRect(top = clipTop) {
                        drawBuilt(frame)
                        decor?.invoke(this, frame)
                    }
                } else {
                    drawBuilt(frame)
                    decor?.invoke(this, frame)
                }
            }
        }

        // 3. Scaffolding + crane, fading out when the building is done.
        val sa = scaffoldAlpha.value
        if (bricklayer && sa > 0.01f) {
            drawScaffold(pal, u, workY = clipTop / u, alpha = sa)
            if (p > 0.01f && p < 0.999f) drawFreshCourse(pal, u, edgeY = clipTop / u, top = buildTop, alpha = sa)
        }

        // 4. Smoke, petals, sparkles.
        if (drawAmbient != null && smoke != null && light > 0f) drawAmbient(frame, lift)
    }
}

/**
 * Uzbek choyxona that rises from the ground as [progress] (0..1) grows.
 * Below 1 it shows scaffolding and a crane; at 1 they fade away, the house gives a small
 * spring hop, then the windows glow and smoke/steam drift up (light, endless).
 *
 * @param animateEntrance build up from 0 on first composition; false renders the target
 *   state immediately (previews, live-updating callers).
 * @param reduceMotion accessibility switch: no build tween, no completion hop, no smoke/steam
 *   or window flicker; the house just shows its current state. The caller decides the value
 *   (there is no common-code API for the platform "reduce motion" setting yet).
 */
@Composable
fun TeaHouse(
    progress: Float,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    animateEntrance: Boolean = true,
    reduceMotion: Boolean = false,
    look: BuildingLook = BuildingLook.Default
) {
    val base = mahallaPalette()
    val pal = remember(base, look) { base.with(look) }
    BuildingScene(
        progress, modifier, contentDescription, animateEntrance, reduceMotion,
        label = "teahouse", pal = pal,
        blueprint = { u -> drawTeaHouse(pal.solid(pal.scaffold), u, glow = 0f, look) },
        drawBuilt = { f -> drawTeaHouse(pal, f.u, glow = f.light * (0.82f + 0.18f * f.flick), look) },
        decor = { f -> drawDecor(pal, look, TeaHouseSpots, f.u, f.light) },
        drawAmbient = { f, lift ->
            val u = f.u
            drawWisps(pal.smoke, Offset(66.5f * u, (13f * u) - lift), u, f.phase, count = 3, rise = 12f, maxR = 2.8f, alpha = f.light)
            drawWisps(pal.smoke, Offset(57.4f * u, (66.6f * u) - lift), u, (f.phase * 1.6f) % 1f, count = 2, rise = 6f, maxR = 1.3f, alpha = f.light * 0.8f)
        }
    )
}

// ---------------------------------------------------------------------------------------------
// Drawing
// ---------------------------------------------------------------------------------------------

internal fun DrawScope.box(color: Color, l: Float, t: Float, r: Float, b: Float, u: Float, radius: Float = 1.5f) {
    drawRoundRect(color, Offset(l * u, t * u), Size((r - l) * u, (b - t) * u), CornerRadius(radius * u))
}

/** Uniform soft shadow: the same rounded box, nudged down. */
internal fun DrawScope.shadowBox(pal: MahallaPalette, l: Float, t: Float, r: Float, b: Float, u: Float, radius: Float = 1.5f) {
    if (pal.shadow.alpha > 0f) box(pal.shadow, l, t + 1.3f, r, b + 1.3f, u, radius)
}

internal fun archPath(l: Float, t: Float, r: Float, b: Float, u: Float): Path {
    val rad = (r - l) / 2f
    return Path().apply {
        moveTo(l * u, b * u)
        lineTo(l * u, (t + rad) * u)
        arcTo(Rect(l * u, t * u, r * u, (t + 2 * rad) * u), 180f, 180f, false)
        lineTo(r * u, b * u)
        close()
    }
}

private val TeaHouseSpots = DecorSpots(
    groundY = 74f,
    flowerXs = listOf(13.5f, 23f, 30.5f, 60f, 77.5f, 85f),
    flagLeft = Offset(28.5f, 23.6f), flagRight = Offset(71.5f, 23.6f)
)

private fun DrawScope.drawTeaHouse(pal: MahallaPalette, u: Float, glow: Float, look: BuildingLook = BuildingLook.Default) {
    // Raised clay platform (supa).
    shadowBox(pal, 6f, 74f, 94f, 82f, u, 2f)
    box(pal.clay, 6f, 74f, 94f, 82f, u, 2f)

    // Back wall + soft shade band under the roof.
    shadowBox(pal, 15f, 42f, 85f, 74f, u, 2f)
    box(pal.plaster, 15f, 40f, 85f, 74f, u, 2f)
    box(pal.plasterShade, 15f, 40f, 85f, 45f, u, 0.5f)
    // Thin warm contour so the wall keeps its edge on a pale (mint) background.
    drawRoundRect(
        pal.wallEdge, Offset(15f * u, 40f * u), Size(70f * u, 34f * u),
        CornerRadius(2f * u), style = Stroke(0.7f * u)
    )
    // Soft gradient shadow cast by the roof onto the wall (volume).
    if (pal.eaveShadow.alpha > 0f) {
        drawRect(
            Brush.verticalGradient(
                listOf(pal.eaveShadow, Color.Transparent),
                startY = 42.4f * u, endY = 56f * u
            ),
            Offset(15.7f * u, 42.4f * u), Size(68.6f * u, 13.6f * u)
        )
    }

    // Windows (arched) with warm light.
    val glass = lerp(pal.glassOff, pal.glow, glow)
    listOf(18.5f, 69.5f).forEach { x ->
        if (glow > 0f) {
            drawCircle(
                Brush.radialGradient(
                    listOf(pal.glow.copy(alpha = 0.45f * glow), Color.Transparent),
                    center = Offset((x + 6f) * u, 56f * u), radius = 11f * u
                ),
                radius = 11f * u, center = Offset((x + 6f) * u, 56f * u)
            )
        }
        drawPath(archPath(x, 48f, x + 12f, 63f, u), pal.woodDark)
        drawPath(archPath(x + 1.2f, 49.2f, x + 10.8f, 61.8f, u), glass)
        drawLine(pal.woodDark, Offset((x + 6f) * u, 49.5f * u), Offset((x + 6f) * u, 62f * u), 0.8f * u)
        drawLine(pal.woodDark, Offset((x + 1.2f) * u, 56f * u), Offset((x + 10.8f) * u, 56f * u), 0.8f * u)
        box(pal.wood, x - 0.8f, 62.6f, x + 12.8f, 64f, u, 0.6f) // sill
    }

    // Carved double door, a warm sliver of light between the leaves.
    drawPath(archPath(43f, 52f, 57f, 74f, u), pal.woodDark)
    drawPath(archPath(44.3f, 53.3f, 55.7f, 74f, u), pal.wood)
    drawLine(lerp(pal.woodDark, pal.glow, glow), Offset(50f * u, 54f * u), Offset(50f * u, 74f * u), 0.9f * u)
    listOf(46.6f, 53.4f).forEach { drawCircle(pal.gold, 0.55f * u, Offset(it * u, 64.5f * u)) }

    // Four wooden columns of the ayvon.
    listOf(9.5f, 37f, 63f, 90.5f).forEach { x ->
        box(pal.wood, x - 1.3f, 43f, x + 1.3f, 74f, u, 0.8f)
        box(pal.woodDark, x - 2.6f, 42f, x + 2.6f, 44.6f, u, 0.8f) // capital
        box(pal.woodDark, x - 2f, 72.2f, x + 2f, 74f, u, 0.6f)     // base
    }

    // Carved beam with a dotted pattern.
    box(pal.woodDark, 5f, 39.8f, 95f, 42.6f, u, 0.8f)
    var dx = 8f
    while (dx < 93f) { drawCircle(pal.gold, 0.45f * u, Offset(dx * u, 41.2f * u)); dx += 3.5f }

    // Upper storey with a lattice (panjara) window.
    shadowBox(pal, 27f, 26f, 73f, 34f, u, 2f)
    box(pal.plaster, 27f, 25f, 73f, 35f, u, 2f)
    box(pal.woodDark, 44f, 27.4f, 56f, 33.2f, u, 1f)
    listOf(47f, 50f, 53f).forEach { drawLine(pal.wood, Offset(it * u, 27.6f * u), Offset(it * u, 33f * u), 0.6f * u) }
    drawLine(pal.wood, Offset(44.2f * u, 30.3f * u), Offset(55.8f * u, 30.3f * u), 0.6f * u)
    if (look.windows > 0) {
        // Two small arched windows either side of the lattice.
        listOf(32f, 63f).forEach { x ->
            drawPath(archPath(x, 27.6f, x + 5f, 33.4f, u), pal.woodDark)
            drawPath(archPath(x + 0.7f, 28.3f, x + 4.3f, 33f, u), lerp(pal.glassOff, pal.glow, glow))
        }
    }
    box(pal.roofTrim, 25f, 23.6f, 75f, 26.2f, u, 1.2f)

    // Chimney (mo'ri).
    box(pal.plasterShade, 64f, 15f, 69f, 24f, u, 0.8f)
    box(pal.roofTrim, 63f, 13.2f, 70f, 15.4f, u, 0.8f)

    // Wide terracotta ayvon roof.
    shadowBox(pal, 3f, 34f, 97f, 40.5f, u, 2f)
    box(pal.roof, 3f, 34f, 97f, 40.5f, u, 2f)
    box(pal.roofTrim, 3f, 38.6f, 97f, 40.5f, u, 1f)

    // Suzani draped on the platform front: red field, gold border and medallions.
    box(pal.suzani, 33f, 74.6f, 67f, 81.6f, u, 1.2f)
    drawRoundRect(
        pal.gold.copy(alpha = 0.9f), Offset(34.2f * u, 75.6f * u), Size(31.6f * u, 5f * u),
        CornerRadius(0.8f * u), style = Stroke(0.35f * u)
    )
    listOf(38.5f, 61.5f).forEach { x ->
        drawCircle(pal.gold, 1.7f * u, Offset(x * u, 78.1f * u))
        drawCircle(pal.suzani, 0.7f * u, Offset(x * u, 78.1f * u))
    }

    // Choynak on the suzani, left of the door so it never covers it; piyola on the right.
    val k = 1.2f
    val cx = 37.5f
    val cy = 73.9f
    fun tx(dx: Float) = (cx + dx * k) * u
    fun ty(dy: Float) = (cy + dy * k) * u
    drawCircle(pal.shadow, 3.5f * k * u, Offset(tx(0f), ty(1.1f)))
    drawArc(pal.teapot, 90f, 180f, false, Offset(tx(-5.6f), ty(-2.9f)), Size(4.4f * k * u, 5.2f * k * u), style = Stroke(1.1f * k * u, cap = StrokeCap.Round))
    drawLine(pal.teapot, Offset(tx(2.6f), ty(-0.3f)), Offset(tx(4.8f), ty(-3.7f)), 1.3f * k * u, StrokeCap.Round)
    drawCircle(pal.teapot, 3.5f * k * u, Offset(tx(0f), ty(0f)))
    box(pal.teapot, cx - 2.2f * k, cy - 4.3f * k, cx + 2.2f * k, cy - 2.7f * k, u, 0.7f)
    drawCircle(pal.teapot, 0.75f * k * u, Offset(tx(0f), ty(-4.6f)))
    if (pal.plaster != pal.teapot) { // cotton-boll (paxta) dots, skipped in the blueprint pass
        listOf(-1.4f to -0.5f, 1.4f to -0.5f, 0f to 1.5f).forEach { (dx, dy) ->
            drawCircle(Color.White.copy(alpha = 0.9f), 0.6f * k * u, Offset(tx(dx), ty(dy)))
        }
    }
    drawArc(pal.plaster, 0f, 180f, true, Offset(70f * u, 69.6f * u), Size(4.6f * u, 4.4f * u))
    drawArc(pal.teapot, 0f, 180f, false, Offset(70f * u, 69.6f * u), Size(4.6f * u, 4.4f * u), style = Stroke(0.6f * u))
    drawLine(pal.teapot, Offset(70f * u, 71.8f * u), Offset(74.6f * u, 71.8f * u), 0.6f * u, StrokeCap.Round)
}

/**
 * The brick course being laid right now: a row of bricks sitting on the build line. How many
 * bricks of the current row are down follows the fractional course, so slow progress (a long
 * focus session) visibly adds a brick every few seconds.
 */
private fun DrawScope.drawFreshCourse(pal: MahallaPalette, u: Float, edgeY: Float, top: Float, alpha: Float) {
    val rowH = 2.2f
    val total = BUILD_BOTTOM - top
    val course = (BUILD_BOTTOM - edgeY) / rowH
    val frac = course - course.toInt()
    val brickW = 3.8f
    val gap = 0.45f
    val left = 8f
    val count = ((92f - left) / (brickW + gap)).toInt()
    val laid = (frac * count).toInt() + 1
    if (edgeY - rowH < top - 1f || edgeY > BUILD_BOTTOM || total <= 0f) return
    val brick = lerp(pal.roof, Color.White, 0.18f).copy(alpha = 0.95f * alpha)
    val offset = if (course.toInt() % 2 == 0) 0f else brickW / 2f
    for (i in 0 until laid.coerceAtMost(count)) {
        val x = left + offset + i * (brickW + gap)
        box(brick, x, edgeY - rowH, x + brickW, edgeY - 0.25f, u, 0.35f)
    }
}

private fun DrawScope.drawScaffold(pal: MahallaPalette, u: Float, workY: Float, alpha: Float) {
    val c = pal.scaffold.copy(alpha = pal.scaffold.alpha * alpha)
    val thin = 0.55f * u
    val top = (workY - 3f).coerceAtLeast(14f)

    // Side towers.
    listOf(1.5f to 6.5f, 93.5f to 98.5f).forEach { (l, r) ->
        drawLine(c, Offset(l * u, 82f * u), Offset(l * u, top * u), thin)
        drawLine(c, Offset(r * u, 82f * u), Offset(r * u, top * u), thin)
        var y = 82f
        while (y - 9f >= top) {
            drawLine(c, Offset(l * u, y * u), Offset(r * u, (y - 9f) * u), thin * 0.8f)
            drawLine(c, Offset(l * u, (y - 9f) * u), Offset(r * u, (y - 9f) * u), thin)
            y -= 9f
        }
    }
    // Plank at the current working height.
    if (workY in 14f..80f) {
        drawLine(c, Offset(1.5f * u, workY * u), Offset(98.5f * u, workY * u), 1.1f * u, StrokeCap.Round)
    }

    // Tower crane: mast on the right, jib over the roof, hook following the build line.
    val k = pal.crane.copy(alpha = alpha)
    drawLine(k, Offset(96f * u, 82f * u), Offset(96f * u, 4f * u), 1.1f * u)
    drawLine(k, Offset(40f * u, 5f * u), Offset(99f * u, 5f * u), 1.1f * u, StrokeCap.Round)
    drawLine(k, Offset(96f * u, 2f * u), Offset(52f * u, 5f * u), 0.5f * u)
    box(k, 97f, 3.4f, 99.6f, 7.4f, u, 0.5f) // counterweight
    val hookY = (workY - 2f).coerceIn(8f, 76f)
    drawLine(k, Offset(58f * u, 5f * u), Offset(58f * u, hookY * u), 0.45f * u)
    box(k, 56.6f, hookY, 59.4f, hookY + 2.2f, u, 0.6f)
}

internal fun DrawScope.drawWisps(
    color: Color, origin: Offset, u: Float, phase: Float,
    count: Int, rise: Float, maxR: Float, alpha: Float
) {
    repeat(count) { i ->
        val t = (phase + i / count.toFloat()) % 1f
        val fade = (t / 0.15f).coerceAtMost(1f) * (1f - t)
        val x = origin.x + sin((t * 2f + i * 0.33f) * PI.toFloat()) * 1.6f * u
        val y = origin.y - t * rise * u
        val radius = (0.9f + t * (maxR - 0.9f)) * u * 1.4f
        val c = Offset(x, y)
        drawCircle(
            Brush.radialGradient(
                listOf(color.copy(alpha = color.alpha * fade * alpha), Color.Transparent),
                center = c, radius = radius
            ),
            radius = radius, center = c
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Previews (commonMain, render in Android Studio): 0, 0.5 and 1 in light and dark.
// ---------------------------------------------------------------------------------------------

@Composable
private fun TeaHouseStates() {
    Row(
        Modifier.background(MaterialTheme.colorScheme.background).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        listOf(0f, 0.5f, 1f).forEach { p ->
            Box(
                Modifier.size(width = 160.dp, height = 150.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(10.dp)
            ) {
                TeaHouse(progress = p, animateEntrance = false)
            }
        }
    }
}

@Preview
@Composable
private fun TeaHouseLightPreview() {
    FocusTheme(darkTheme = false) { TeaHouseStates() }
}

@Preview
@Composable
private fun TeaHouseDarkPreview() {
    FocusTheme(darkTheme = true) { TeaHouseStates() }
}
