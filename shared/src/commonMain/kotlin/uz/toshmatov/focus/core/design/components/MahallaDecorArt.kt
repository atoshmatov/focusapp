package uz.toshmatov.focus.core.design.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp

/*
 * Mahalla street parts (lamps, walls, wells, benches, bridges, ponds, flower beds, plane trees) in the
 * same palette as the buildings. Every function takes an anchor in px and [s] = px per dp of map
 * space, so the map (one static ground Canvas) and the catalog previews share one drawing.
 * [variant] (0..3) gives each part a small stable twist in colour or shape.
 */

private fun DrawScope.rect(c: Color, l: Float, t: Float, w: Float, h: Float, s: Float, r: Float = 0f) =
    drawRoundRect(c, Offset(l, t), Size(w * s, h * s), CornerRadius(r * s))

/** Street lamp, 21 dp tall, standing at ([x], [baseY]). */
internal fun DrawScope.drawStreetLamp(pal: MahallaPalette, x: Float, baseY: Float, s: Float, variant: Int) {
    val tall = if (variant % 2 == 0) 0f else 2f
    drawOval(pal.shadow, Offset(x - 3f * s, baseY - 0.8f * s), Size(6f * s, 1.8f * s))
    rect(pal.woodDark, x - 1.6f * s, baseY - 1.2f * s, 3.2f, 1.2f, s, 0.4f)
    drawLine(pal.woodDark, Offset(x, baseY), Offset(x, baseY - (17f + tall) * s), 1.1f * s)
    val top = baseY - (21.5f + tall) * s
    // Warm halo, then the lantern and its little glazed cap.
    drawCircle(pal.glow.copy(alpha = 0.22f), 5.5f * s, Offset(x, top + 2.6f * s))
    rect(lerp(pal.glassOff, pal.glow, 0.85f), x - 1.9f * s, top + 0.8f * s, 3.8f, 4f, s, 0.8f)
    val cap = if (variant < 2) pal.roofTrim else pal.tile
    drawPath(
        Path().apply {
            moveTo(x - 2.6f * s, top + 1f * s); lineTo(x + 2.6f * s, top + 1f * s); lineTo(x, top - 1.6f * s); close()
        },
        cap
    )
    drawLine(pal.woodDark, Offset(x - 2f * s, top + 4.8f * s), Offset(x + 2f * s, top + 4.8f * s), 0.7f * s)
}

/** Wooden bench, 14 dp wide, standing at ([x], [baseY]); variants with and without a backrest. */
internal fun DrawScope.drawBench(pal: MahallaPalette, x: Float, baseY: Float, s: Float, variant: Int) {
    val wood = if (variant % 2 == 0) pal.wood else lerp(pal.wood, pal.roof, 0.35f)
    drawOval(pal.shadow, Offset(x - 7.5f * s, baseY - 1f * s), Size(15f * s, 2f * s))
    listOf(-5.4f, 5.4f).forEach { dx ->
        drawLine(pal.woodDark, Offset(x + dx * s, baseY), Offset(x + dx * s, baseY - 3f * s), 0.9f * s)
    }
    if (variant < 2) {
        listOf(-5.4f, 5.4f).forEach { dx ->
            drawLine(pal.woodDark, Offset(x + dx * s, baseY - 3f * s), Offset(x + dx * s, baseY - 6.2f * s), 0.8f * s)
        }
        rect(wood, x - 7f * s, baseY - 6.6f * s, 14f, 1.5f, s, 0.6f)
    }
    rect(wood, x - 7f * s, baseY - 3.8f * s, 14f, 1.6f, s, 0.6f)
    drawLine(pal.woodDark.copy(alpha = 0.5f), Offset(x - 6.6f * s, baseY - 2.3f * s), Offset(x + 6.6f * s, baseY - 2.3f * s), 0.4f * s)
}

/** Flower bed (gulzor), 18 x 6 dp, centred on ([cx], [cy]). */
internal fun DrawScope.drawFlowerBed(pal: MahallaPalette, cx: Float, cy: Float, s: Float, variant: Int) {
    val soil = lerp(pal.mud, pal.woodDark, 0.35f)
    rect(pal.plasterShade, cx - 9.4f * s, cy - 3.2f * s, 18.8f, 6.4f, s, 3.2f)
    rect(soil, cx - 8.6f * s, cy - 2.5f * s, 17.2f, 5f, s, 2.5f)
    val blooms = listOf(pal.fruit, pal.blossom, pal.gold, pal.tentD)
    val r = SeededRandom(0x51ed + variant * 7919)
    for (i in 0 until 5) {
        val bx = cx + (-6.4f + i * 3.2f) * s
        val by = cy + (if (i % 2 == 0) -0.4f else 0.6f) * s
        drawCircle(pal.leafDark, 2.1f * s, Offset(bx, by + 0.4f * s))
        drawCircle(pal.leaf, 1.6f * s, Offset(bx - 0.3f * s, by))
        val c = blooms[(i + variant) % blooms.size]
        repeat(2) {
            drawCircle(c, 0.75f * s, Offset(bx + (r.nextSigned() * 1.2f) * s, by - (0.4f + r.nextInt(10) / 10f) * s))
        }
    }
}

/** Village well with a little roof and a bucket, 14 dp wide, 14 dp tall, standing at ([x], [baseY]). */
internal fun DrawScope.drawWell(pal: MahallaPalette, x: Float, baseY: Float, s: Float, variant: Int) {
    drawOval(pal.shadow, Offset(x - 7.5f * s, baseY - 1.2f * s), Size(15f * s, 2.4f * s))
    // Posts and rope behind the ring.
    listOf(-5f, 5f).forEach { dx ->
        drawLine(pal.woodDark, Offset(x + dx * s, baseY - 4f * s), Offset(x + dx * s, baseY - 11.5f * s), 1f * s)
    }
    drawLine(pal.woodDark, Offset(x - 5f * s, baseY - 10.4f * s), Offset(x + 5f * s, baseY - 10.4f * s), 0.8f * s)
    drawLine(pal.woodDark.copy(alpha = 0.7f), Offset(x + 0.5f * s, baseY - 10.4f * s), Offset(x + 0.5f * s, baseY - 7.6f * s), 0.4f * s)
    rect(pal.wood, x - 0.6f * s, baseY - 7.8f * s, 2.2f, 2f, s, 0.4f)
    // Stone ring with a dark water mouth on top.
    rect(pal.plaster, x - 6f * s, baseY - 5.2f * s, 12f, 5.2f, s, 1.2f)
    listOf(-3f, 0.4f, 3.6f).forEach { dx ->
        drawLine(pal.plasterShade, Offset(x + dx * s, baseY - 5f * s), Offset(x + dx * s, baseY - 2.6f * s), 0.5f * s)
    }
    drawLine(pal.plasterShade, Offset(x - 5.6f * s, baseY - 2.6f * s), Offset(x + 5.6f * s, baseY - 2.6f * s), 0.5f * s)
    drawOval(lerp(pal.water, Color.Black, 0.35f), Offset(x - 5f * s, baseY - 6.1f * s), Size(10f * s, 1.9f * s))
    // Roof.
    val roof = when (variant) { 0 -> pal.roof; 1 -> pal.tile; 2 -> pal.roofTrim; else -> pal.domeBlue }
    drawPath(
        Path().apply {
            moveTo(x - 7.4f * s, baseY - 11f * s); lineTo(x + 7.4f * s, baseY - 11f * s)
            lineTo(x + 3.4f * s, baseY - 14.2f * s); lineTo(x - 3.4f * s, baseY - 14.2f * s); close()
        },
        roof
    )
    drawLine(lerp(roof, Color.Black, 0.25f), Offset(x - 7.4f * s, baseY - 11f * s), Offset(x + 7.4f * s, baseY - 11f * s), 0.6f * s)
}

/** Plank footbridge across a horizontal ariq whose centre line is [waterY]; 9 x 8 dp. */
internal fun DrawScope.drawFootbridge(pal: MahallaPalette, cx: Float, waterY: Float, s: Float, variant: Int) {
    val deck = if (variant % 2 == 0) pal.wood else pal.plasterShade
    val edge = if (variant % 2 == 0) pal.woodDark else pal.wallEdge
    drawOval(pal.shadow, Offset(cx - 5f * s, waterY - 3.4f * s), Size(10f * s, 7.6f * s))
    rect(deck, cx - 4.2f * s, waterY - 4f * s, 8.4f, 8f, s, 1f)
    for (i in 1..4) {
        val y = waterY + (-4f + i * 1.6f) * s
        drawLine(edge.copy(alpha = 0.5f), Offset(cx - 3.8f * s, y), Offset(cx + 3.8f * s, y), 0.35f * s)
    }
    listOf(-4.4f, 4.4f).forEach { dx ->
        drawLine(edge, Offset(cx + dx * s, waterY - 4.4f * s), Offset(cx + dx * s, waterY + 4.4f * s), 0.9f * s)
        drawCircle(edge, 0.8f * s, Offset(cx + dx * s, waterY - 4.4f * s))
        drawCircle(edge, 0.8f * s, Offset(cx + dx * s, waterY + 4.4f * s))
    }
}

/** Hovuz on a round guzar island at a junction, centred on ([cx], [cy]); 23 dp across. */
internal fun DrawScope.drawGuzarPond(pal: MahallaPalette, cx: Float, cy: Float, s: Float, variant: Int, island: Color) {
    val c = Offset(cx, cy)
    drawCircle(island, 11.5f * s, c)
    drawCircle(pal.wallEdge.copy(alpha = 0.5f), 11.5f * s, c, style = Stroke(0.8f * s))
    drawCircle(pal.plasterShade, 9f * s, c)
    drawCircle(pal.water, 7.6f * s, c)
    drawArc(
        pal.waterHi, startAngle = 200f, sweepAngle = 70f, useCenter = false,
        topLeft = Offset(cx - 5.4f * s, cy - 5.4f * s), size = Size(10.8f * s, 10.8f * s),
        style = Stroke(0.9f * s)
    )
    // Lily pads, one to three of them.
    val pads = listOf(Offset(2.8f, 2.2f), Offset(-3.2f, 1.6f), Offset(0.6f, -3.6f))
    pads.take(1 + variant % 3).forEach { p ->
        drawCircle(pal.leaf, 1.6f * s, Offset(cx + p.x * s, cy + p.y * s))
        drawCircle(pal.blossom, 0.6f * s, Offset(cx + (p.x + 0.4f) * s, cy + (p.y - 0.3f) * s))
    }
}

/** Big chinor (plane tree), 34 dp wide, 42 dp tall, standing at ([x], [baseY]). */
internal fun DrawScope.drawPlaneTree(pal: MahallaPalette, x: Float, baseY: Float, s: Float, variant: Int) {
    val k = 0.9f + 0.05f * variant
    val leaf = if (variant == 3) lerp(pal.leaf, pal.gold, 0.28f) else pal.leaf
    val leafDark = if (variant == 3) lerp(pal.leafDark, pal.gold, 0.18f) else pal.leafDark
    drawOval(pal.shadow, Offset(x - 13f * s, baseY - 2f * s), Size(26f * s, 4f * s))
    rect(pal.woodDark, x - 2.6f * s, baseY - 19f * s, 5.2f, 19f, s, 1.6f)
    rect(pal.wood, x - 2.6f * s, baseY - 19f * s, 3f, 19f, s, 1.4f)
    drawLine(pal.woodDark, Offset(x, baseY - 14f * s), Offset(x - 7f * s, baseY - 22f * s), 1.6f * s)
    drawLine(pal.woodDark, Offset(x + 0.5f * s, baseY - 16f * s), Offset(x + 7f * s, baseY - 24f * s), 1.4f * s)
    fun lobe(c: Color, dx: Float, dy: Float, r: Float) =
        drawCircle(c, r * k * s, Offset(x + dx * k * s, baseY - (19f + dy * k) * s))
    lobe(leafDark, -9f, 6f, 9f); lobe(leafDark, 9f, 6f, 9f); lobe(leafDark, 0f, 15f, 11f)
    lobe(leaf, -6f, 8f, 7.5f); lobe(leaf, 6.5f, 8.5f, 7.5f); lobe(leaf, 0f, 15.5f, 8.5f); lobe(leaf, -1f, 4.5f, 6f)
}

/**
 * Low wall around the plots of a full block, rect in px. Gates (gaps) sit in the middle of the top and
 * bottom sides, right in front of the bridges. Variant 0/3 = paxsa (rammed clay), 1 = brick, 2 = sopol
 * panjara (glazed lattice).
 */
internal fun DrawScope.drawBlockWall(
    pal: MahallaPalette, l: Float, t: Float, r: Float, b: Float, s: Float, variant: Int,
    /** Half-width of each gate opening, in dp. */
    gateHalf: Float = 7f
) {
    val th = 2.6f * s
    val gate = gateHalf * s
    val mx = (l + r) / 2f
    val style = if (variant == 3) 0 else variant
    // Horizontal runs (with gates) and full vertical sides.
    listOf(l to mx - gate, mx + gate to r).forEach { (a, z) ->
        wallRun(pal, a, t - th / 2f, z - a, th, horizontal = true, style = style, s = s)
        wallRun(pal, a, b - th / 2f, z - a, th, horizontal = true, style = style, s = s)
    }
    wallRun(pal, l - th / 2f, t, th, b - t, horizontal = false, style = style, s = s)
    wallRun(pal, r - th / 2f, t, th, b - t, horizontal = false, style = style, s = s)
    // Pillars at the corners and at both sides of each gate.
    val pillar = if (style == 2) pal.tile else pal.plaster
    listOf(
        l to t, r to t, l to b, r to b,
        mx - gate to t, mx + gate to t, mx - gate to b, mx + gate to b
    ).forEach { (px, py) ->
        drawRoundRect(pal.shadow, Offset(px - 2.1f * s, py - 1.5f * s), Size(4.2f * s, 4.2f * s), CornerRadius(0.8f * s))
        drawRoundRect(pillar, Offset(px - 2f * s, py - 2f * s), Size(4f * s, 4f * s), CornerRadius(0.8f * s))
        drawRoundRect(pal.wallEdge, Offset(px - 2f * s, py - 2f * s), Size(4f * s, 4f * s), CornerRadius(0.8f * s), style = Stroke(0.4f * s))
    }
}

private fun DrawScope.wallRun(
    pal: MahallaPalette, x: Float, y: Float, w: Float, h: Float,
    horizontal: Boolean, style: Int, s: Float
) {
    if (w <= 0f || h <= 0f) return
    val len = if (horizontal) w else h
    when (style) {
        1 -> { // Brick: warm red-brown with short joints.
            val brick = lerp(pal.roof, pal.clay, 0.45f)
            drawRect(brick, Offset(x, y), Size(w, h))
            val joint = lerp(brick, Color.Black, 0.25f)
            var k = 3f * s
            var i = 0
            while (k < len) {
                if (horizontal) drawLine(joint, Offset(x + k, y + if (i % 2 == 0) 0f else h / 2f), Offset(x + k, y + if (i % 2 == 0) h / 2f else h), 0.35f * s)
                else drawLine(joint, Offset(x + if (i % 2 == 0) 0f else w / 2f, y + k), Offset(x + if (i % 2 == 0) w / 2f else w, y + k), 0.35f * s)
                k += 3f * s; i++
            }
        }
        2 -> { // Sopol panjara: two glazed rails with a diagonal lattice between them.
            val rail = pal.tile
            val lattice = lerp(pal.tile, pal.plaster, 0.35f)
            val step = 2.6f * s
            var k = 0f
            while (k < len) {
                val e = minOf(k + step, len)
                if (horizontal) {
                    drawLine(lattice, Offset(x + k, y), Offset(x + e, y + h), 0.4f * s)
                    drawLine(lattice, Offset(x + e, y), Offset(x + k, y + h), 0.4f * s)
                } else {
                    drawLine(lattice, Offset(x, y + k), Offset(x + w, y + e), 0.4f * s)
                    drawLine(lattice, Offset(x + w, y + k), Offset(x, y + e), 0.4f * s)
                }
                k += step
            }
            if (horizontal) {
                drawLine(rail, Offset(x, y), Offset(x + w, y), 0.6f * s)
                drawLine(rail, Offset(x, y + h), Offset(x + w, y + h), 0.6f * s)
            } else {
                drawLine(rail, Offset(x, y), Offset(x, y + h), 0.6f * s)
                drawLine(rail, Offset(x + w, y), Offset(x + w, y + h), 0.6f * s)
            }
        }
        else -> { // Paxsa: rammed clay with a pale coping line.
            drawRect(pal.mud, Offset(x, y), Size(w, h))
            if (horizontal) {
                drawLine(pal.mudShade, Offset(x, y + h), Offset(x + w, y + h), 0.7f * s)
                drawLine(pal.plaster, Offset(x, y + 0.3f * s), Offset(x + w, y + 0.3f * s), 0.5f * s)
            } else {
                drawLine(pal.mudShade, Offset(x + w, y), Offset(x + w, y + h), 0.7f * s)
                drawLine(pal.plaster, Offset(x + 0.3f * s, y), Offset(x + 0.3f * s, y + h), 0.5f * s)
            }
        }
    }
}

