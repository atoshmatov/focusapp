package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import uz.toshmatov.focus.domain.model.BuildingType
import kotlin.math.PI
import kotlin.math.sin

/*
 * The other four mahalla buildings. Same 100 x 90 unit box, same MahallaPalette and the same
 * BuildingScene engine as TeaHouse (build-up, scaffold, hop, ambient loop); this file only
 * contains what is specific to each building: its drawing and its "alive" detail.
 */

/** Single entry point: picks the building for a session tier ([BuildingType.forMinutes]). */
@Composable
fun MahallaBuilding(
    type: BuildingType,
    progress: Float,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    animateEntrance: Boolean = true,
    reduceMotion: Boolean = false,
    look: BuildingLook = BuildingLook.Default
) {
    val level = LocalMahallaDecay.current
    val decay by animateFloatAsState(level.severity, tween(900), label = "buildingDecay")
    val seed = remember(look) { stableSeed(look.toString()) }
    val m = (if (look.mirrored) modifier.graphicsLayer { scaleX = -1f } else modifier).mahallaDecayed(decay, seed)
    when (type) {
        BuildingType.HOUSE -> CourtyardHouse(progress, m, contentDescription, animateEntrance, reduceMotion, look)
        BuildingType.TEA_HOUSE -> TeaHouse(progress, m, contentDescription, animateEntrance, reduceMotion, look)
        BuildingType.BAZAAR -> BazaarRow(progress, m, contentDescription, animateEntrance, reduceMotion, look)
        BuildingType.GARDEN -> PomegranateGarden(progress, m, contentDescription, animateEntrance, reduceMotion, look)
        BuildingType.DOME -> DomeAndMinaret(progress, m, contentDescription, animateEntrance, reduceMotion, look)
    }
}

// ---------------------------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------------------------

/** Arched window: dark frame, glass that lerps from unlit to warm, soft halo, sill. */
private fun DrawScope.litArch(
    pal: MahallaPalette, u: Float, l: Float, t: Float, r: Float, b: Float, glow: Float,
    inset: Float = 1f, sill: Boolean = true
) {
    val cx = (l + r) / 2f
    val cy = (t + b) / 2f
    if (glow > 0f) {
        drawCircle(
            Brush.radialGradient(
                listOf(pal.glow.copy(alpha = 0.42f * glow), Color.Transparent),
                center = Offset(cx * u, cy * u), radius = (b - t) * 0.95f * u
            ),
            radius = (b - t) * 0.95f * u, center = Offset(cx * u, cy * u)
        )
    }
    drawPath(archPath(l, t, r, b, u), pal.woodDark)
    drawPath(archPath(l + inset, t + inset, r - inset, b - inset * 0.6f, u), lerp(pal.glassOff, pal.glow, glow))
    drawLine(pal.woodDark, Offset(cx * u, (t + inset) * u), Offset(cx * u, (b - inset * 0.6f) * u), 0.55f * u)
    if (sill) box(pal.wood, l - 0.7f, b - 0.9f, r + 0.7f, b + 0.5f, u, 0.5f)
}

/** Draws [block] into a layer faded by [a] (used for the grow-in of the garden). */
private inline fun DrawScope.layerAlpha(a: Float, block: DrawScope.() -> Unit) {
    if (a <= 0.001f) return
    if (a >= 0.999f) {
        block()
        return
    }
    drawIntoCanvas { it.saveLayer(Rect(Offset.Zero, size), Paint().apply { alpha = a }) }
    block()
    drawIntoCanvas { it.restore() }
}

/** Four-point twinkle used for the dome glints. */
private fun DrawScope.sparkle(c: Offset, r: Float, alpha: Float) {
    if (alpha <= 0.01f || r <= 0f) return
    val col = Color.White.copy(alpha = alpha.coerceIn(0f, 1f))
    drawLine(col, Offset(c.x - r, c.y), Offset(c.x + r, c.y), r * 0.22f, StrokeCap.Round)
    drawLine(col, Offset(c.x, c.y - r), Offset(c.x, c.y + r), r * 0.22f, StrokeCap.Round)
    val d = r * 0.5f
    drawLine(col.copy(alpha = col.alpha * 0.6f), Offset(c.x - d, c.y - d), Offset(c.x + d, c.y + d), r * 0.12f, StrokeCap.Round)
    drawLine(col.copy(alpha = col.alpha * 0.6f), Offset(c.x - d, c.y + d), Offset(c.x + d, c.y - d), r * 0.12f, StrokeCap.Round)
}

// ---------------------------------------------------------------------------------------------
// 1. Courtyard house (hovli uy)
// ---------------------------------------------------------------------------------------------

private const val HOUSE_TOP = 30f

@Composable
internal fun CourtyardHouse(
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
        label = "house", pal = pal, buildTop = HOUSE_TOP,
        blueprint = { u -> drawHouse(pal.solid(pal.scaffold), u, glow = 0f, look) },
        drawBuilt = { f -> drawHouse(pal, f.u, glow = f.light * (0.82f + 0.18f * f.flick), look) },
        decor = { f -> drawDecor(pal, look, HouseSpots, f.u, f.light) },
        drawAmbient = { f, lift ->
            // Smoke from the tandir chimney on the roof.
            drawWisps(pal.smoke, Offset(81.5f * f.u, 31f * f.u - lift), f.u, f.phase, count = 3, rise = 13f, maxR = 2.9f, alpha = f.light)
        }
    )
}

private val HouseSpots = DecorSpots(
    groundY = 77f,
    flowerXs = listOf(7f, 29f, 36.5f, 47.5f, 64f, 88f),
    flagLeft = Offset(33f, 42f), flagRight = Offset(93f, 42f)
)

private fun DrawScope.drawHouse(pal: MahallaPalette, u: Float, glow: Float, look: BuildingLook) {
    // Packed-earth yard.
    shadowBox(pal, 4f, 77f, 96f, 82f, u, 2f)
    box(pal.clay, 4f, 77f, 96f, 82f, u, 2f)

    // House body (loy-g'isht), soft shade band under the flat roof, warm contour.
    shadowBox(pal, 34f, 47f, 92f, 77.5f, u, 2f)
    box(pal.mud, 34f, 45f, 92f, 77.5f, u, 2f)
    box(pal.mudShade, 34f, 45f, 92f, 51f, u, 0.5f)
    drawRoundRect(
        pal.wallEdge, Offset(34f * u, 45f * u), Size(58f * u, 32.5f * u),
        CornerRadius(2f * u), style = Stroke(0.7f * u)
    )
    if (pal.eaveShadow.alpha > 0f) {
        drawRect(
            Brush.verticalGradient(listOf(pal.eaveShadow, Color.Transparent), startY = 48f * u, endY = 62f * u),
            Offset(34.7f * u, 48f * u), Size(56.6f * u, 14f * u)
        )
    }
    // Mud-brick courses on the plain right-hand wall.
    if (pal.mudShade != pal.mud) {
        listOf(60f to 0f, 66f to 3f, 72f to 0f).forEach { (y, off) ->
            var x = 75f + off
            while (x < 90f) {
                drawLine(pal.mudShade.copy(alpha = 0.55f), Offset(x * u, y * u), Offset((x + 4.2f) * u, y * u), 0.5f * u, StrokeCap.Round)
                x += 6f
            }
        }
    }

    // Flat clay roof with a parapet, beam ends peeking out below it.
    shadowBox(pal, 31f, 42f, 95f, 48f, u, 1.5f)
    box(pal.roof, 31f, 42f, 95f, 48f, u, 1.5f)
    box(pal.roofTrim, 31f, 46.2f, 95f, 48f, u, 1f)
    var bx = 36f
    while (bx < 92f) { drawCircle(pal.wood, 0.85f * u, Offset(bx * u, 50f * u)); bx += 5f }

    // Chimney of the tandir on the roof.
    box(pal.clay, 77.5f, 33f, 85.5f, 43f, u, 0.8f)
    box(pal.mudShade, 82.2f, 33f, 85.5f, 43f, u, 0.8f)
    box(pal.roofTrim, 76.5f, 31.2f, 86.5f, 33.4f, u, 0.8f)

    // Ayvon: carved beam, two columns, a deeper shaded wall behind.
    box(pal.mudShade, 40f, 54.5f, 72f, 77.5f, u, 0.4f)
    box(pal.woodDark, 37.5f, 51.6f, 74.5f, 54.6f, u, 0.8f)
    var dx = 40f
    while (dx < 73f) { drawCircle(pal.gold, 0.4f * u, Offset(dx * u, 53.1f * u)); dx += 3.2f }
    listOf(39.6f, 72.4f).forEach { x ->
        box(pal.wood, x - 1.2f, 54.6f, x + 1.2f, 77.5f, u, 0.7f)
        box(pal.woodDark, x - 2.1f, 54.2f, x + 2.1f, 56.2f, u, 0.7f)
        box(pal.woodDark, x - 1.8f, 75.8f, x + 1.8f, 77.5f, u, 0.5f)
    }
    litArch(pal, u, 43.4f, 59.5f, 48.4f, 69.5f, glow, inset = 0.9f)
    litArch(pal, u, 62.6f, 59.5f, 67.6f, 69.5f, glow, inset = 0.9f)

    // Door with a sliver of warm light.
    drawPath(archPath(50.4f, 58f, 60.6f, 77.5f, u), pal.woodDark)
    drawPath(archPath(51.6f, 59.2f, 59.4f, 77.5f, u), pal.wood)
    drawLine(lerp(pal.woodDark, pal.glow, glow), Offset(55.5f * u, 60f * u), Offset(55.5f * u, 77.5f * u), 0.8f * u)
    listOf(53.8f, 57.2f).forEach { drawCircle(pal.gold, 0.5f * u, Offset(it * u, 69f * u)) }

    if (look.windows == 0) {
        // Strings of dried red peppers on the right wall.
        drawLine(pal.woodDark, Offset(82f * u, 52f * u), Offset(82f * u, 67f * u), 0.35f * u)
        listOf(55.5f to 0.7f, 59f to -0.7f, 62.5f to 0.7f, 66f to -0.5f).forEach { (y, dxx) ->
            drawCircle(pal.fruit, 1.3f * u, Offset((82f + dxx) * u, y * u))
            drawCircle(Color.White.copy(alpha = 0.35f), 0.4f * u, Offset((81.6f + dxx) * u, (y - 0.5f) * u))
        }
    } else {
        // One or two square windows with wooden shutters instead.
        val xs = if (look.windows == 1) listOf(79.5f) else listOf(76f, 84.5f)
        xs.forEach { x ->
            box(pal.woodDark, x, 56f, x + 6f, 63.5f, u, 0.6f)
            box(lerp(pal.glassOff, pal.glow, glow), x + 0.8f, 56.8f, x + 5.2f, 62.7f, u, 0.4f)
            drawLine(pal.woodDark, Offset((x + 3f) * u, 56.8f * u), Offset((x + 3f) * u, 62.7f * u), 0.45f * u)
            box(pal.wood, x - 0.6f, 63.2f, x + 6.6f, 64.4f, u, 0.4f)
        }
    }

    // Courtyard wall + gate on the left, a green branch looking over it.
    shadowBox(pal, 4f, 62f, 35f, 77.5f, u, 1.2f)
    box(pal.mud, 4f, 61.5f, 35f, 77.5f, u, 1.2f)
    drawRoundRect(
        pal.wallEdge, Offset(4f * u, 61.5f * u), Size(31f * u, 16f * u),
        CornerRadius(1.2f * u), style = Stroke(0.6f * u)
    )
    box(pal.mudShade, 3f, 59.8f, 36f, 63.4f, u, 1.2f)
    drawCircle(pal.leafDark, 3.4f * u, Offset(29.5f * u, 58.6f * u))
    drawCircle(pal.leaf, 3f * u, Offset(28.8f * u, 58f * u))
    drawCircle(pal.leaf, 2.2f * u, Offset(32.6f * u, 59.2f * u))
    drawPath(archPath(10.5f, 64.5f, 25.5f, 77.5f, u), pal.woodDark)
    drawPath(archPath(11.9f, 65.9f, 24.1f, 77.5f, u), pal.wood)
    drawLine(pal.woodDark, Offset(18f * u, 66.5f * u), Offset(18f * u, 77.5f * u), 0.7f * u)
    listOf(16.6f, 19.4f).forEach { drawCircle(pal.gold, 0.5f * u, Offset(it * u, 72.5f * u)) }
}

// ---------------------------------------------------------------------------------------------
// 2. Bazaar row (rasta)
// ---------------------------------------------------------------------------------------------

private const val BAZAAR_TOP = 22f

@Composable
internal fun BazaarRow(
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
        label = "bazaar", pal = pal, buildTop = BAZAAR_TOP,
        blueprint = { u -> drawBazaar(pal.solid(pal.scaffold), u, glow = 0f, sway = 0f, goodsShift = look.windows) },
        // The awnings and bunting sway a little, the lamps glow; both only once finished.
        drawBuilt = { f -> drawBazaar(pal, f.u, glow = f.light * (0.82f + 0.18f * f.flick), sway = f.sway * f.light, goodsShift = look.windows) },
        decor = { f -> drawDecor(pal, look, BazaarSpots, f.u, f.light) }
    )
}

private val BazaarSpots = DecorSpots(
    groundY = 76.5f,
    flowerXs = listOf(9f, 22f, 32f, 45f, 55f, 91f),
    flagLeft = Offset(4f, 24f), flagRight = Offset(96f, 24f)
)

private fun DrawScope.drawBazaar(pal: MahallaPalette, u: Float, glow: Float, sway: Float, goodsShift: Int) {
    val tents = listOf(pal.tentA, pal.tentB, pal.tentC, pal.tentD)

    // Raised clay floor.
    shadowBox(pal, 4f, 76.5f, 96f, 82f, u, 2f)
    box(pal.clay, 4f, 76.5f, 96f, 82f, u, 2f)

    // Shaded back of the stalls + the shadow the awnings cast on it.
    box(pal.plasterShade, 5f, 40f, 95f, 77f, u, 1.5f)
    if (pal.eaveShadow.alpha > 0f) {
        drawRect(
            Brush.verticalGradient(listOf(pal.eaveShadow, Color.Transparent), startY = 40f * u, endY = 56f * u),
            Offset(5f * u, 40f * u), Size(90f * u, 16f * u)
        )
    }

    // Wooden posts.
    listOf(4f, 27f, 50f, 73f, 96f).forEach { x -> box(pal.wood, x - 0.85f, 24f, x + 0.85f, 77f, u, 0.4f) }

    // Counters with goods.
    for (i in 0 until 4) {
        val x0 = 4f + 23f * i
        val cx = x0 + 11.5f
        val l = x0 + 1.8f
        val r = x0 + 21.2f
        shadowBox(pal, l, 63f, r, 77f, u, 0.8f)
        box(pal.wood, l, 63f, r, 77f, u, 0.8f)
        box(pal.woodDark, l - 0.5f, 61.8f, r + 0.5f, 64f, u, 0.8f)
        listOf(0.33f, 0.66f).forEach {
            val x = l + (r - l) * it
            drawLine(pal.woodDark.copy(alpha = 0.55f), Offset(x * u, 65f * u), Offset(x * u, 76f * u), 0.5f * u)
        }
        val top = 61.8f
        when ((i + goodsShift) % 4) {
            0 -> { // apples
                fun apple(x: Float, y: Float, c: Color) {
                    drawCircle(c, 1.95f * u, Offset(x * u, y * u))
                    drawCircle(Color.White.copy(alpha = 0.55f), 0.4f * u, Offset((x - 0.7f) * u, (y - 0.7f) * u))
                    drawLine(pal.woodDark, Offset(x * u, (y - 1.8f) * u), Offset((x + 0.2f) * u, (y - 2.6f) * u), 0.3f * u, StrokeCap.Round)
                }
                listOf(-5.4f, -1.8f, 1.8f, 5.4f).forEachIndexed { k, dx -> apple(cx + dx, top - 1.95f, if (k == 1) pal.melon else pal.fruit) }
                listOf(-3.6f, 0f, 3.6f).forEachIndexed { k, dx -> apple(cx + dx, top - 5.3f, if (k == 2) pal.melon else pal.fruit) }
                listOf(-1.8f, 1.8f).forEach { dx -> apple(cx + dx, top - 8.6f, pal.fruit) }
            }
            1 -> { // pomegranates
                fun pom(x: Float, y: Float) {
                    drawCircle(pal.suzani, 2.35f * u, Offset(x * u, y * u))
                    drawCircle(Color.White.copy(alpha = 0.4f), 0.5f * u, Offset((x - 0.8f) * u, (y - 0.8f) * u))
                    listOf(-0.7f, 0f, 0.7f).forEach { drawCircle(pal.gold, 0.32f * u, Offset((x + it) * u, (y - 2.45f + kotlin.math.abs(it) * 0.4f) * u)) }
                }
                listOf(-4.8f, 0f, 4.8f).forEach { pom(cx + it, top - 2.3f) }
                listOf(-2.4f, 2.4f).forEach { pom(cx + it, top - 6.5f) }
            }
            2 -> { // non (bread) stack + a standing loaf
                listOf(-2.2f to 0f, -1.6f to 3.1f, -2.4f to 6.1f).forEach { (dx, dy) ->
                    drawOval(pal.bread, Offset((cx + dx - 5.4f) * u, (top - 3.1f - dy) * u), Size(10.8f * u, 3.2f * u))
                    drawOval(pal.gold.copy(alpha = 0.55f), Offset((cx + dx - 2.2f) * u, (top - 2.4f - dy) * u), Size(4.4f * u, 1.5f * u))
                }
                val sx = cx + 6.3f
                val sy = top - 4.2f
                drawCircle(pal.bread, 4.1f * u, Offset(sx * u, sy * u))
                drawCircle(pal.gold.copy(alpha = 0.7f), 2.6f * u, Offset(sx * u, sy * u), style = Stroke(0.5f * u))
                listOf(-0.9f to -0.6f, 0.9f to -0.3f, 0f to 0.9f).forEach { (dx, dy) ->
                    drawCircle(pal.woodDark.copy(alpha = 0.55f), 0.3f * u, Offset((sx + dx) * u, (sy + dy) * u))
                }
            }
            else -> { // melons
                drawOval(pal.melon, Offset((cx - 9.2f) * u, (top - 7.4f) * u), Size(8.6f * u, 7.4f * u))
                drawOval(pal.leafDark.copy(alpha = 0.6f), Offset((cx - 7.2f) * u, (top - 7.4f) * u), Size(4.6f * u, 7.4f * u), style = Stroke(0.5f * u))
                drawLine(pal.leafDark.copy(alpha = 0.6f), Offset((cx - 4.9f) * u, (top - 7.4f) * u), Offset((cx - 4.9f) * u, top * u), 0.5f * u)
                val yellow = lerp(pal.gold, pal.bread, 0.3f)
                drawOval(yellow, Offset((cx - 0.4f) * u, (top - 6.2f) * u), Size(8.6f * u, 6.2f * u))
                drawOval(pal.woodDark.copy(alpha = 0.3f), Offset((cx + 1.6f) * u, (top - 6.2f) * u), Size(4.6f * u, 6.2f * u), style = Stroke(0.45f * u))
                // a cut slice resting on top: green rind, red flesh
                drawArc(pal.melon, 0f, 180f, true, Offset((cx + 1.4f) * u, (top - 11.4f) * u), Size(5.6f * u, 5.6f * u))
                drawArc(pal.fruit, 0f, 180f, true, Offset((cx + 2.1f) * u, (top - 11.4f) * u), Size(4.2f * u, 4.2f * u))
            }
        }
    }

    // Awnings (they sway a touch), each with a hanging lamp.
    for (i in 0 until 4) {
        val x0 = 4f + 23f * i
        val c = tents[i]
        val dir = if (i % 2 == 0) 1f else -1f
        rotate(degrees = sway * 1.3f * dir, pivot = Offset((x0 + 11.5f) * u, 29f * u)) {
            val roofPath = Path().apply {
                moveTo((x0 - 0.4f) * u, 38.5f * u)
                lineTo((x0 + 3.2f) * u, 28.6f * u)
                lineTo((x0 + 19.8f) * u, 28.6f * u)
                lineTo((x0 + 23.4f) * u, 38.5f * u)
                close()
            }
            drawPath(roofPath, c)
            drawLine(Color.White.copy(alpha = 0.28f), Offset((x0 + 3.6f) * u, 29.6f * u), Offset((x0 + 19.4f) * u, 29.6f * u), 0.7f * u, StrokeCap.Round)
            // striped valance with scalloped edge
            val sw = 23f / 4f
            for (j in 0 until 4) {
                val sc = if (j % 2 == 0) c else pal.plaster
                val sx = x0 + sw * j
                box(sc, sx, 38f, sx + sw, 42f, u, 0f)
                drawArc(sc, 0f, 180f, true, Offset(sx * u, (42f - sw / 2f) * u), Size(sw * u, sw * u))
            }
            drawLine(pal.shadow, Offset(x0 * u, 38.4f * u), Offset((x0 + 23f) * u, 38.4f * u), 0.5f * u)
            // lamp
            val lx = x0 + 11.5f
            drawLine(pal.woodDark, Offset(lx * u, 44.5f * u), Offset(lx * u, 46.3f * u), 0.3f * u)
            if (glow > 0f) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(pal.glow.copy(alpha = 0.5f * glow), Color.Transparent),
                        center = Offset(lx * u, 47.6f * u), radius = 6f * u
                    ),
                    radius = 6f * u, center = Offset(lx * u, 47.6f * u)
                )
            }
            drawCircle(lerp(pal.glassOff, pal.glow, glow), 1.2f * u, Offset(lx * u, 47.6f * u))
            drawCircle(pal.woodDark, 1.2f * u, Offset(lx * u, 47.6f * u), style = Stroke(0.3f * u))
        }
    }

    // Bunting between the end posts.
    val sag = Path().apply {
        moveTo(4f * u, 25f * u)
        quadraticTo(50f * u, 30.5f * u, 96f * u, 25f * u)
    }
    drawPath(sag, pal.woodDark, style = Stroke(0.4f * u))
    val tri = Path()
    for (k in 0 until 15) {
        val t = (k + 0.5f) / 15f
        val x = 4f + 92f * t
        val y = 25f + 11f * t * (1f - t) // follows the quadratic sag above
        val swing = sway * 0.5f * (if (k % 2 == 0) 1f else -1f)
        tri.reset()
        tri.moveTo((x - 1.7f) * u, y * u)
        tri.lineTo((x + 1.7f) * u, y * u)
        tri.lineTo((x + swing) * u, (y + 3.9f) * u)
        tri.close()
        drawPath(tri, tents[k % 4])
    }
}

// ---------------------------------------------------------------------------------------------
// 3. Garden (bog')
// ---------------------------------------------------------------------------------------------

private const val GARDEN_TOP = 14f

@Composable
internal fun PomegranateGarden(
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
        label = "garden", pal = pal, buildTop = GARDEN_TOP, bricklayer = false,
        blueprint = { u -> drawGarden(pal.solid(pal.scaffold), u, p = 1f) },
        drawBuilt = { f -> drawGarden(pal, f.u, p = f.p) },
        decor = { f -> if (f.p >= 0.2f) drawDecor(pal, look, GardenSpots, f.u, f.light) },
        drawAmbient = { f, lift ->
            val u = f.u
            // Petals and leaves drifting down from the crown.
            for (i in 0 until 6) {
                val t = (f.phase + i / 6f) % 1f
                val a = (t / 0.12f).coerceAtMost(1f) * (1f - t)
                val x = 21f + (i * 7.9f) % 26f + sin((t * 2f + i * 0.45f) * PI.toFloat()) * 3.2f + t * 5f
                val y = 33f + t * 44f
                val c = if (i % 2 == 0) pal.blossom else lerp(pal.leaf, pal.gold, 0.35f)
                rotate(degrees = t * 480f + i * 40f, pivot = Offset(x * u, y * u - lift)) {
                    drawOval(c.copy(alpha = a), Offset((x - 0.95f) * u, y * u - lift - 0.5f * u), Size(1.9f * u, 1f * u))
                }
            }
            // Light gliding over the pond.
            val sx = 62f + f.phase * 28f
            val sa = sin(f.phase * PI.toFloat())
            drawLine(pal.waterHi.copy(alpha = 0.9f * sa), Offset((sx - 2f) * u, 73.3f * u - lift), Offset((sx + 2f) * u, 73.3f * u - lift), 0.7f * u, StrokeCap.Round)
            val sx2 = 62f + ((f.phase + 0.5f) % 1f) * 28f
            val sa2 = sin(((f.phase + 0.5f) % 1f) * PI.toFloat())
            drawLine(pal.waterHi.copy(alpha = 0.7f * sa2), Offset((sx2 - 1.5f) * u, 76.2f * u - lift), Offset((sx2 + 1.5f) * u, 76.2f * u - lift), 0.6f * u, StrokeCap.Round)
        }
    )
}

private val GardenSpots = DecorSpots(
    groundY = 79f,
    flowerXs = listOf(8f, 14f, 24f, 41f, 59f, 92f),
    flagLeft = null, flagRight = null
)

private fun DrawScope.drawGarden(pal: MahallaPalette, u: Float, p: Float) {
    // Ground, pond and bench appear first; the tree then grows out of the ground.
    layerAlpha((p / 0.2f).coerceIn(0f, 1f)) {
        // Lawn.
        shadowBox(pal, 4f, 76f, 96f, 82.5f, u, 3f)
        box(pal.grass, 4f, 76f, 96f, 82.5f, u, 3f)
        listOf(14f, 52f, 71f, 90f).forEach { x ->
            drawLine(pal.leaf, Offset(x * u, 80.4f * u), Offset((x - 0.9f) * u, 78.6f * u), 0.5f * u, StrokeCap.Round)
            drawLine(pal.leaf, Offset(x * u, 80.4f * u), Offset((x + 0.9f) * u, 78.8f * u), 0.5f * u, StrokeCap.Round)
        }

        // Pond: stone rim, water, highlights, a lily pad with a bloom.
        drawOval(pal.shadow, Offset(57.5f * u, 68.8f * u), Size(37f * u, 13.2f * u))
        drawOval(pal.clay, Offset(57.5f * u, 67.5f * u), Size(37f * u, 13.2f * u))
        drawOval(pal.water, Offset(59.4f * u, 69.2f * u), Size(33.2f * u, 9.6f * u))
        drawOval(pal.woodDark.copy(alpha = 0.16f), Offset(59.4f * u, 69.2f * u), Size(33.2f * u, 3.6f * u))
        drawLine(pal.waterHi.copy(alpha = 0.8f), Offset(66f * u, 73f * u), Offset(72f * u, 73f * u), 0.6f * u, StrokeCap.Round)
        drawLine(pal.waterHi.copy(alpha = 0.8f), Offset(79f * u, 76f * u), Offset(86f * u, 76f * u), 0.6f * u, StrokeCap.Round)
        drawOval(pal.leaf, Offset(79.5f * u, 70.4f * u), Size(5.2f * u, 2.3f * u))
        drawCircle(pal.blossom, 0.9f * u, Offset(82.6f * u, 71.4f * u))

        // Bench.
        listOf(44.6f, 54.6f).forEach { x ->
            box(pal.woodDark, x, 63.4f, x + 1.4f, 70.5f, u, 0.4f)
            box(pal.woodDark, x + 0.1f, 72f, x + 1.3f, 77.5f, u, 0.4f)
        }
        box(pal.wood, 43.2f, 63.2f, 56.8f, 65.4f, u, 0.6f)
        box(pal.wood, 43.2f, 66.2f, 56.8f, 67.6f, u, 0.6f)
        box(pal.wood, 43.2f, 69.8f, 56.8f, 72.2f, u, 0.6f)
    }

    // Tree: scales up from its roots, fades in over the first few percent.
    val s = if (p <= 0.002f) 0f else 0.2f + 0.8f * p
    layerAlpha((p / 0.1f).coerceIn(0f, 1f)) {
        if (pal.shadow.alpha > 0f) drawOval(pal.shadow, Offset(19f * u, 77.3f * u), Size(30f * u, 3.6f * u))
        scale(scaleX = s, scaleY = s, pivot = Offset(34f * u, 78.5f * u)) {
            // Trunk and branches.
            val trunk = Path().apply {
                moveTo(30.2f * u, 79f * u)
                lineTo(32.2f * u, 56f * u)
                lineTo(36f * u, 56f * u)
                lineTo(38.2f * u, 79f * u)
                close()
            }
            drawPath(trunk, pal.wood)
            drawPath(
                Path().apply {
                    moveTo(34.2f * u, 79f * u); lineTo(34.4f * u, 56f * u); lineTo(36f * u, 56f * u); lineTo(38.2f * u, 79f * u); close()
                },
                pal.woodDark.copy(alpha = 0.3f)
            )
            drawLine(pal.wood, Offset(34f * u, 58f * u), Offset(24f * u, 47f * u), 1.9f * u, StrokeCap.Round)
            drawLine(pal.wood, Offset(34.6f * u, 56f * u), Offset(45.5f * u, 45f * u), 1.9f * u, StrokeCap.Round)

            // Crown: a darker underside, the main body, light on the upper left.
            val puffs = listOf(
                Triple(34f, 37f, 13f), Triple(22f, 45f, 9.5f), Triple(46f, 44f, 10f),
                Triple(26f, 30f, 9f), Triple(42f, 29.5f, 9.5f), Triple(34f, 24f, 8.5f)
            )
            puffs.forEach { (x, y, r) -> drawCircle(pal.leafDark, r * u, Offset((x + 0.8f) * u, (y + 2f) * u)) }
            puffs.forEach { (x, y, r) -> drawCircle(pal.leaf, r * u, Offset(x * u, y * u)) }
            if (pal.leaf != pal.leafDark) {
                puffs.forEach { (x, y, r) ->
                    drawCircle(Color.White.copy(alpha = 0.1f), r * 0.62f * u, Offset((x - 1.8f) * u, (y - 2.2f) * u))
                }
            }
            // Blossoms, then the pomegranates ripening in the last 40%.
            listOf(31f to 31f, 44f to 25f, 24f to 40f, 38f to 43f, 29f to 22f).forEach { (x, y) ->
                drawCircle(pal.blossom, 0.85f * u, Offset(x * u, y * u))
            }
            val ripe = ((p - 0.6f) / 0.4f).coerceIn(0f, 1f)
            if (ripe > 0f) {
                listOf(
                    28f to 38f, 40f to 34f, 34f to 47f, 46f to 46f, 21f to 47f, 36f to 27.5f, 27f to 29f, 44f to 39f
                ).forEach { (x, y) ->
                    drawCircle(pal.fruit, 2.2f * ripe * u, Offset(x * u, y * u))
                    drawCircle(Color.White.copy(alpha = 0.5f), 0.45f * ripe * u, Offset((x - 0.8f) * u, (y - 0.8f) * u))
                    drawCircle(pal.gold, 0.55f * ripe * u, Offset(x * u, (y - 2f * ripe) * u))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 4. Dome and minaret (gumbaz va minora)
// ---------------------------------------------------------------------------------------------

private const val DOME_TOP = 11f
private const val DOME_CX = 35f

@Composable
internal fun DomeAndMinaret(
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
        label = "dome", pal = pal, buildTop = DOME_TOP,
        blueprint = { u -> drawDome(pal.solid(pal.scaffold), u, glow = 0f) },
        drawBuilt = { f -> drawDome(pal, f.u, glow = f.light * (0.82f + 0.18f * f.flick)) },
        decor = { f -> drawDecor(pal, look, DomeSpots, f.u, f.light) },
        drawAmbient = { f, lift ->
            val u = f.u
            // A soft band of light slides over the dome once per loop.
            val sweepT = f.phase / 0.55f
            if (sweepT < 1f) {
                val x = 17f + sweepT * 36f
                val a = 0.34f * sin(sweepT * PI.toFloat()) * f.light
                val dome = Path().apply {
                    arcTo(Rect(21f * u, 26f * u - lift, 49f * u, 64f * u - lift), 180f, 180f, false)
                    close()
                }
                clipPath(dome) {
                    drawRect(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = a), Color.Transparent),
                            startX = (x - 5f) * u, endX = (x + 5f) * u
                        ),
                        Offset((x - 5f) * u, 26f * u - lift), Size(10f * u, 19f * u)
                    )
                }
            }
            sparkle(Offset(29.5f * u, 31.5f * u - lift), 2.7f * u * f.flick, f.flick * f.light)
            sparkle(Offset(80f * u, 13.4f * u - lift), 2.3f * u * (1f - f.flick), (1f - f.flick) * f.light)
        }
    )
}

private val DomeSpots = DecorSpots(
    groundY = 77f,
    flowerXs = listOf(10f, 22f, 48f, 60f, 66f, 92f),
    flagLeft = Offset(10.5f, 54.5f), flagRight = Offset(59.5f, 54.5f)
)

private fun DrawScope.drawDome(pal: MahallaPalette, u: Float, glow: Float) {
    val cx = DOME_CX

    // Stone platform.
    shadowBox(pal, 6f, 77f, 94f, 82f, u, 2f)
    box(pal.clay, 6f, 77f, 94f, 82f, u, 2f)

    // Low hall.
    shadowBox(pal, 8f, 56f, 62f, 77.5f, u, 2f)
    box(pal.plaster, 8f, 54.5f, 62f, 77.5f, u, 2f)
    box(pal.plasterShade, 8f, 54.5f, 62f, 59.5f, u, 0.5f)
    drawRoundRect(
        pal.wallEdge, Offset(8f * u, 54.5f * u), Size(54f * u, 23f * u),
        CornerRadius(2f * u), style = Stroke(0.7f * u)
    )
    if (pal.eaveShadow.alpha > 0f) {
        drawRect(
            Brush.verticalGradient(listOf(pal.eaveShadow, Color.Transparent), startY = 57f * u, endY = 66f * u),
            Offset(8.7f * u, 57f * u), Size(52.6f * u, 9f * u)
        )
    }
    // Turquoise tile band with gold studs.
    box(pal.tile, 8.7f, 58.2f, 61.3f, 60f, u, 0.3f)
    var sx = 11f
    while (sx < 60f) { drawCircle(pal.gold, 0.38f * u, Offset(sx * u, 59.1f * u)); sx += 3.6f }

    // Portal (iwan) with a tiled arch frame and a carved door.
    drawPath(archPath(cx - 9.5f, 61.5f, cx + 9.5f, 77.5f, u), pal.tile)
    drawPath(archPath(cx - 8.1f, 62.9f, cx + 8.1f, 77.5f, u), pal.woodDark)
    drawPath(archPath(cx - 5.3f, 67f, cx + 5.3f, 77.5f, u), pal.wood)
    drawLine(lerp(pal.woodDark, pal.glow, glow), Offset(cx * u, 68.5f * u), Offset(cx * u, 77.5f * u), 0.8f * u)
    listOf(cx - 2.4f, cx + 2.4f).forEach { drawCircle(pal.gold, 0.5f * u, Offset(it * u, 73.5f * u)) }

    litArch(pal, u, 13f, 63f, 19.6f, 72.5f, glow)
    litArch(pal, u, 50.4f, 63f, 57f, 72.5f, glow)

    // Drum under the dome, tile ring, three small lit windows.
    shadowBox(pal, 24f, 46f, 46f, 56f, u, 1f)
    box(pal.plaster, 24f, 44.8f, 46f, 55.5f, u, 1f)
    box(pal.plasterShade, 24f, 44.8f, 46f, 47.6f, u, 0.5f)
    box(pal.tile, 24f, 52.3f, 46f, 53.8f, u, 0.3f)
    listOf(29f, 33.5f, 38f).forEach { litArch(pal, u, it, 48.2f, it + 3.2f, 52.1f, glow, inset = 0.55f, sill = false) }

    // Dome: flat blue, shaded right half, ribs, a highlight, finial.
    val dTop = 26f
    val dRect = Rect(Offset((cx - 14f) * u, dTop * u), Size(28f * u, 38f * u))
    drawArc(pal.domeBlue, 180f, 180f, true, dRect.topLeft, dRect.size)
    clipRect(left = cx * u) { drawArc(pal.domeShade, 180f, 180f, true, dRect.topLeft, dRect.size) }
    if (pal.domeBlue != pal.domeShade) {
        listOf(9f, 19f).forEach { w ->
            drawArc(
                pal.domeShade.copy(alpha = 0.7f), 180f, 180f, false,
                Offset((cx - w / 2f) * u, dTop * u), Size(w * u, 38f * u), style = Stroke(0.5f * u)
            )
        }
        drawArc(
            Color.White.copy(alpha = 0.38f), 200f, 55f, false,
            Offset((cx - 11f) * u, (dTop + 3f) * u), Size(22f * u, 32f * u), style = Stroke(1f * u, cap = StrokeCap.Round)
        )
    }
    box(pal.tile, cx - 14.6f, 43.8f, cx + 14.6f, 45.6f, u, 0.5f)
    drawLine(pal.gold, Offset(cx * u, dTop * u), Offset(cx * u, 19.8f * u), 0.8f * u, StrokeCap.Round)
    drawCircle(pal.gold, 1.2f * u, Offset(cx * u, 19.2f * u))

    // Minaret: a slim flared plinth that grows out of the tapering shaft, balcony, lantern, blue cap.
    val mx = 80f
    fun hw(y: Float) = 3.2f + (y - 36f) / 28f * 1.3f // half width of the shaft at height y
    val plinthTop = 69.5f
    val plinthTopHw = hw(plinthTop) + 0.35f // nearly the shaft width: no ledge, just a soft flare
    val plinthBotHw = hw(77.5f) + 2.1f
    fun plinth(right: Boolean) = Path().apply {
        val l = if (right) mx else mx - plinthTopHw
        val lb = if (right) mx else mx - plinthBotHw
        val r = if (right) mx + plinthTopHw else mx
        val rb = if (right) mx + plinthBotHw else mx
        moveTo(l * u, plinthTop * u); lineTo(r * u, plinthTop * u)
        // concave flare via a quadratic curve to the base corner
        quadraticTo(r * u, 75f * u, rb * u, 77.5f * u)
        lineTo(lb * u, 77.5f * u)
        quadraticTo(l * u, 75f * u, l * u, plinthTop * u)
        close()
    }
    drawPath(plinth(false), pal.plaster)
    drawPath(plinth(true), pal.plasterShade)
    val shaftBottom = 70.5f
    val shaft = Path().apply {
        moveTo((mx - hw(shaftBottom)) * u, shaftBottom * u); lineTo((mx + hw(shaftBottom)) * u, shaftBottom * u)
        lineTo((mx + hw(36f)) * u, 36f * u); lineTo((mx - hw(36f)) * u, 36f * u); close()
    }
    drawPath(shaft, pal.plaster)
    drawPath(
        Path().apply {
            moveTo(mx * u, shaftBottom * u); lineTo((mx + hw(shaftBottom)) * u, shaftBottom * u)
            lineTo((mx + hw(36f)) * u, 36f * u); lineTo(mx * u, 36f * u); close()
        },
        pal.plasterShade
    )
    // Tile band marking the shaft/plinth joint, then the bands up the shaft.
    box(pal.tile, mx - hw(67f), 66.5f, mx + hw(67f), 68f, u, 0.3f)
    listOf(58f, 49f, 40f).forEach { y -> box(pal.tile, mx - hw(y), y, mx + hw(y), y + 2.5f, u, 0.3f) }
    box(pal.clay, 74f, 33.8f, 86f, 36.4f, u, 0.8f)
    listOf(75.4f, 79.2f, 83f).forEach { box(pal.mudShade, it, 36.4f, it + 1.6f, 38.2f, u, 0.4f) }
    box(pal.plaster, 76.6f, 25.4f, 83.4f, 34f, u, 1f)
    box(pal.plasterShade, 80f, 25.4f, 83.4f, 34f, u, 1f)
    litArch(pal, u, 78.4f, 27.4f, 81.6f, 33.4f, glow, inset = 0.55f, sill = false)
    drawPath(
        Path().apply { moveTo(75.8f * u, 25.8f * u); lineTo(84.2f * u, 25.8f * u); lineTo(mx * u, 15.2f * u); close() },
        pal.domeBlue
    )
    drawPath(
        Path().apply { moveTo(mx * u, 25.8f * u); lineTo(84.2f * u, 25.8f * u); lineTo(mx * u, 15.2f * u); close() },
        pal.domeShade
    )
    drawCircle(pal.gold, 1.1f * u, Offset(mx * u, 14.2f * u))
}
