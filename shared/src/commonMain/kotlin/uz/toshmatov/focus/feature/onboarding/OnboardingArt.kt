package uz.toshmatov.focus.feature.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.toshmatov.focus.core.design.theme.CalmMint
import uz.toshmatov.focus.core.design.theme.ForestInk
import uz.toshmatov.focus.core.design.theme.MutedGreen
import uz.toshmatov.focus.core.design.theme.PureWhite
import uz.toshmatov.focus.core.design.theme.SoftSage
import uz.toshmatov.focus.core.design.theme.WarningAmber

/*
 * Onboarding illustrations drawn on a 100 x 100 grid (scaled to the canvas) in a soft "clay" style:
 * vertical gradients, a light top-left highlight, soft ground shadows and big-eyed friendly faces.
 * The palette is the app's Calm Organic set plus a few warm accents that only exist in the art.
 */

private val Tomato = Color(0xFFE8664E)
private val TomatoDeep = Color(0xFFC94A36)
private val TomatoLight = Color(0xFFF59C86)
private val LeafLight = Color(0xFF6FB07F)
private val Terracotta = Color(0xFFD99062)
private val TerracottaDeep = Color(0xFFB9704A)
private val FlameOuter = Color(0xFFF0852D)
private val FlameInner = Color(0xFFFFD76A)
private val Blush = Color(0xFFF08A7A)
private val PencilBody = Color(0xFFF2B84B)
private val PencilBodyDeep = Color(0xFFD99A2B)
private val PencilWood = Color(0xFFF1D3AC)
private val PaperShade = Color(0xFFEAF0E8)

/** Illustration for pager [page] (0 pomodoro, 1 streak, 2 tasks); [active] triggers the entrance. */
@Composable
internal fun OnboardingArt(page: Int, active: Boolean, modifier: Modifier = Modifier) {
    // Body springs in (scale + slide up) when the page settles; the accent object pops a beat later.
    val body = remember { Animatable(0f) }
    val accent = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) {
            body.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow))
        } else {
            body.snapTo(0f)
            accent.snapTo(0f)
        }
    }
    LaunchedEffect(active) {
        if (active) {
            delay(180)
            accent.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    Box(
        modifier = modifier
            .size(224.dp)
            .graphicsLayer {
                val p = body.value
                scaleX = 0.82f + 0.18f * p
                scaleY = 0.82f + 0.18f * p
                translationY = (1f - p) * 28.dp.toPx()
            }
            .drawBehind {
                // Soft sage disc behind the character.
                drawCircle(
                    Brush.verticalGradient(listOf(SoftSage, SoftSage.copy(alpha = 0.55f))),
                    radius = size.minDimension / 2f
                )
            }
    ) {
        Canvas(Modifier.size(224.dp)) {
            scale(size.minDimension / 100f, pivot = Offset.Zero) {
                when (page) {
                    0 -> drawPomodoroArt(accent.value)
                    1 -> drawStreakArt(accent.value)
                    else -> drawTasksArt(accent.value)
                }
            }
        }
    }
}

// ---------- shared clay helpers (grid units) ----------

private fun DrawScope.groundShadow(cx: Float, cy: Float, rx: Float, ry: Float) {
    for (i in 0..2) {
        val g = i * 0.18f
        drawOval(
            ForestInk.copy(alpha = 0.05f),
            Offset(cx - rx * (1f + g), cy - ry * (1f + g)),
            Size(rx * 2f * (1f + g), ry * 2f * (1f + g))
        )
    }
}

private fun DrawScope.softCardShadow(l: Float, t: Float, w: Float, h: Float, r: Float) {
    for (i in 3 downTo 1) {
        drawRoundRect(
            ForestInk.copy(alpha = 0.04f),
            Offset(l - i * 0.8f, t + 1.5f + i * 0.9f),
            Size(w + i * 1.6f, h + i * 1.2f),
            CornerRadius(r + i)
        )
    }
}

private fun DrawScope.face(cx: Float, cy: Float, gap: Float = 10f, eye: Float = 4.2f) {
    listOf(cx - gap, cx + gap).forEach { x ->
        drawCircle(ForestInk, eye, Offset(x, cy))
        drawCircle(PureWhite, eye * 0.38f, Offset(x - eye * 0.3f, cy - eye * 0.35f))
    }
    listOf(cx - gap - 6.5f, cx + gap + 6.5f).forEach { x ->
        drawOval(Blush.copy(alpha = 0.4f), Offset(x - 3.2f, cy + 3f), Size(6.4f, 3.8f))
    }
    val smile = Path().apply {
        moveTo(cx - 3.4f, cy + 4.2f)
        quadraticTo(cx, cy + 8.2f, cx + 3.4f, cy + 4.2f)
    }
    drawPath(smile, ForestInk, style = Stroke(1.5f, cap = StrokeCap.Round))
}

private fun DrawScope.highlight(cx: Float, cy: Float, rx: Float, ry: Float, angle: Float = -30f) {
    rotate(angle, Offset(cx, cy)) {
        drawOval(PureWhite.copy(alpha = 0.32f), Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
    }
}

private fun DrawScope.leaf(base: Offset, tip: Offset, bulge: Float, a: Color, b: Color) {
    val mid = Offset((base.x + tip.x) / 2f, (base.y + tip.y) / 2f)
    val dx = tip.x - base.x
    val dy = tip.y - base.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy)
    val nx = -dy / len * bulge
    val ny = dx / len * bulge
    val path = Path().apply {
        moveTo(base.x, base.y)
        quadraticTo(mid.x + nx, mid.y + ny, tip.x, tip.y)
        quadraticTo(mid.x - nx, mid.y - ny, base.x, base.y)
        close()
    }
    drawPath(path, Brush.linearGradient(listOf(a, b), base, tip))
}

private fun flamePath(cx: Float, baseY: Float, h: Float): Path {
    val w = h * 0.72f
    val top = baseY - h
    return Path().apply {
        moveTo(cx + 0.06f * w, top)
        cubicTo(cx + 0.05f * w, top + 0.3f * h, cx + 0.5f * w, baseY - 0.58f * h, cx + 0.5f * w, baseY - 0.3f * h)
        cubicTo(cx + 0.5f * w, baseY - 0.1f * h, cx + 0.28f * w, baseY, cx, baseY)
        cubicTo(cx - 0.28f * w, baseY, cx - 0.5f * w, baseY - 0.1f * h, cx - 0.5f * w, baseY - 0.32f * h)
        cubicTo(cx - 0.5f * w, baseY - 0.5f * h, cx - 0.22f * w, baseY - 0.54f * h, cx - 0.14f * w, top + 0.36f * h)
        cubicTo(cx - 0.1f * w, top + 0.2f * h, cx - 0.02f * w, top + 0.08f * h, cx + 0.06f * w, top)
        close()
    }
}

private fun DrawScope.drawFlame(cx: Float, baseY: Float, h: Float) {
    drawPath(
        flamePath(cx, baseY, h),
        Brush.verticalGradient(listOf(Color(0xFFF7A23A), FlameOuter), baseY - h, baseY)
    )
    drawPath(
        flamePath(cx, baseY - h * 0.04f, h * 0.55f),
        Brush.verticalGradient(listOf(FlameInner, Color(0xFFFFB84D)), baseY - h * 0.6f, baseY)
    )
}

private fun DrawScope.sparkle(cx: Float, cy: Float, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy - r)
        quadraticTo(cx, cy, cx + r, cy)
        quadraticTo(cx, cy, cx, cy + r)
        quadraticTo(cx, cy, cx - r, cy)
        quadraticTo(cx, cy, cx, cy - r)
        close()
    }
    drawPath(p, color)
}

/** Scales the drawing around its own anchor with a pop value (0..1, may overshoot). */
private fun DrawScope.pop(value: Float, cx: Float, cy: Float, block: DrawScope.() -> Unit) {
    val s = value.coerceAtLeast(0.001f)
    withTransform({ scale(s, s, Offset(cx, cy)) }) { block() }
}

// ---------- (a) Pomodoro: tomato with headphones and a small timer ----------

private fun DrawScope.drawPomodoroArt(accent: Float) {
    val c = Offset(46f, 60f)
    groundShadow(46f, 89f, 28f, 3.6f)

    // Headphone band sits behind the tomato crown, ear cups beside it.
    val band = Path().apply { arcTo(androidx.compose.ui.geometry.Rect(Offset(10f, 22f), Size(72f, 72f)), 180f, 180f, true) }
    drawPath(band, CalmMint, style = Stroke(4.4f, cap = StrokeCap.Round))

    // Tomato body.
    drawOval(
        Brush.radialGradient(
            listOf(TomatoLight, Tomato, TomatoDeep),
            center = Offset(c.x - 9f, c.y - 10f),
            radius = 40f
        ),
        Offset(c.x - 30f, c.y - 26f),
        Size(60f, 54f)
    )
    highlight(c.x - 14f, c.y - 14f, 6.5f, 3.2f)

    // Crown leaves and stem.
    val crown = Offset(46f, 34.5f)
    listOf(-70f, -35f, 35f, 70f).forEach { deg ->
        val rad = deg * (kotlin.math.PI.toFloat() / 180f)
        val tip = Offset(crown.x + kotlin.math.sin(rad) * 15f, crown.y - kotlin.math.cos(rad) * 5f + 8f)
        leaf(crown, tip, 4f, LeafLight, CalmMint)
    }
    drawRoundRect(CalmMint, Offset(44.6f, 27.5f), Size(2.8f, 8f), CornerRadius(1.4f))

    face(c.x, c.y + 1f)

    // Ear cups, drawn over the band ends.
    listOf(10f, 82f).forEach { x ->
        drawRoundRect(
            Brush.verticalGradient(listOf(MutedGreen, CalmMint), 49f, 69f),
            Offset(x - 4.6f, 49f),
            Size(9.2f, 20f),
            CornerRadius(4.6f)
        )
        drawRoundRect(PureWhite.copy(alpha = 0.3f), Offset(x - 2.8f, 51.5f), Size(2f, 7f), CornerRadius(1f))
    }

    // Small timer, pops in at the lower right.
    pop(accent, 76f, 77f) {
        val t = Offset(76f, 77f)
        drawCircle(ForestInk.copy(alpha = 0.08f), 14.2f, Offset(t.x, t.y + 1.8f))
        drawCircle(
            Brush.verticalGradient(listOf(PureWhite, PaperShade), t.y - 13f, t.y + 13f),
            13f, t
        )
        drawCircle(CalmMint, 13f, t, style = Stroke(2.6f))
        drawRoundRect(CalmMint, Offset(t.x - 2.6f, t.y - 18.2f), Size(5.2f, 3.4f), CornerRadius(1.4f))
        drawLine(ForestInk, t, Offset(t.x, t.y - 7f), 1.9f, StrokeCap.Round)
        drawLine(ForestInk, t, Offset(t.x + 5f, t.y + 2.4f), 1.9f, StrokeCap.Round)
        drawCircle(ForestInk, 1.5f, t)
    }
}

// ---------- (b) Streak: sprout in a pot with a small flame ----------

private fun DrawScope.drawStreakArt(accent: Float) {
    groundShadow(46f, 90f, 24f, 3.4f)

    // Stem and leaves.
    val stem = Path().apply {
        moveTo(46f, 60f)
        cubicTo(46f, 52f, 47f, 46f, 47f, 38f)
    }
    drawPath(stem, CalmMint, style = Stroke(3.6f, cap = StrokeCap.Round))
    leaf(Offset(46.6f, 46f), Offset(27f, 33f), 5.6f, LeafLight, CalmMint)
    leaf(Offset(47f, 40f), Offset(66f, 26f), 6f, LeafLight, CalmMint)
    leaf(Offset(46.6f, 56f), Offset(35f, 52f), 3.2f, LeafLight, CalmMint)

    // Pot: tapered body and a rim.
    val pot = Path().apply {
        moveTo(26f, 66f)
        lineTo(66f, 66f)
        lineTo(62f, 86f)
        quadraticTo(61.4f, 90f, 57f, 90f)
        lineTo(35f, 90f)
        quadraticTo(30.6f, 90f, 30f, 86f)
        close()
    }
    drawPath(pot, Brush.verticalGradient(listOf(Terracotta, TerracottaDeep), 66f, 90f))
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFFE5A67A), Terracotta), 59f, 68f),
        Offset(22f, 59f), Size(48f, 9f), CornerRadius(4.5f)
    )
    drawRoundRect(PureWhite.copy(alpha = 0.28f), Offset(26f, 60.4f), Size(14f, 2.2f), CornerRadius(1.1f))
    face(46f, 76f, gap = 8.5f, eye = 3.8f)

    // Flame at the upper right, with two sparkles.
    pop(accent, 78f, 50f) {
        drawOval(FlameOuter.copy(alpha = 0.14f), Offset(66f, 36f), Size(24f, 24f))
        drawFlame(78f, 56f, 24f)
        sparkle(90f, 36f, 3.2f, WarningAmber.copy(alpha = 0.85f))
        sparkle(68f, 38f, 2.2f, FlameInner)
    }
}

// ---------- (c) Tasks: checklist paper with three ticks and a pencil ----------

private fun DrawScope.drawTasksArt(accent: Float) {
    groundShadow(46f, 91f, 26f, 3f)

    rotate(-4f, Offset(46f, 50f)) {
        softCardShadow(20f, 10f, 52f, 78f, 7f)
        drawRoundRect(
            Brush.verticalGradient(listOf(PureWhite, PaperShade), 10f, 88f),
            Offset(20f, 10f), Size(52f, 78f), CornerRadius(7f)
        )
        // Binding strip at the top.
        drawRoundRect(CalmMint, Offset(20f, 10f), Size(52f, 5.5f), CornerRadius(3f))

        face(46f, 27f, gap = 8f, eye = 3.6f)

        listOf(48f, 63f, 78f).forEachIndexed { i, y ->
            drawCircle(CalmMint, 4.6f, Offset(29f, y))
            drawCircle(PureWhite.copy(alpha = 0.22f), 2.2f, Offset(27.8f, y - 1.2f))
            val tick = Path().apply {
                moveTo(26.8f, y + 0.1f)
                lineTo(28.5f, y + 1.9f)
                lineTo(31.6f, y - 1.6f)
            }
            drawPath(tick, PureWhite, style = Stroke(1.5f, cap = StrokeCap.Round))
            drawRoundRect(SoftSage, Offset(37f, y - 2.4f), Size(if (i == 1) 22f else 27f, 4.8f), CornerRadius(2.4f))
        }
    }

    // Pencil, drops in with a small overshoot.
    pop(accent, 70f, 74f) {
        rotate(38f, Offset(70f, 74f)) {
            val l = 66f
            val t = 46f
            drawRoundRect(
                Brush.horizontalGradient(listOf(PencilBody, PencilBodyDeep), l, l + 8f),
                Offset(l, t), Size(8f, 30f), CornerRadius(1.6f)
            )
            drawRoundRect(PureWhite.copy(alpha = 0.3f), Offset(l + 1.4f, t + 3f), Size(1.8f, 22f), CornerRadius(0.9f))
            drawRoundRect(Blush, Offset(l, t - 4f), Size(8f, 6f), CornerRadius(2.4f))
            drawRoundRect(MutedGreen, Offset(l, t + 1.6f), Size(8f, 2.4f), CornerRadius(0.6f))
            val tip = Path().apply {
                moveTo(l, t + 30f)
                lineTo(l + 8f, t + 30f)
                lineTo(l + 4f, t + 39f)
                close()
            }
            drawPath(tip, PencilWood)
            val lead = Path().apply {
                moveTo(l + 2.6f, t + 35.4f)
                lineTo(l + 5.4f, t + 35.4f)
                lineTo(l + 4f, t + 39f)
                close()
            }
            drawPath(lead, ForestInk)
        }
    }
}
