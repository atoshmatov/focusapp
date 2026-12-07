package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.theme.CalmMintLight

/** Maps focused minutes to a growth stage 0..3 (seed, sprout, sapling, bloom). */
fun growthStageForMinutes(minutes: Int): Int = when {
    minutes < 5 -> 0
    minutes < 15 -> 1
    minutes < 30 -> 2
    else -> 3
}

/** Gentle Canvas plant. Never wilts: a shorter session simply stops at an earlier stage. */
@Composable
fun GrowthPlant(
    stage: Int,
    description: String,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp
) {
    val target = ((stage.coerceIn(0, 3) + 1) / 4f)
    var start by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(target) { start = target }
    val p by animateFloatAsState(
        targetValue = start,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "growth"
    )
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    // Dark theme: leaf/stem/soil must hold >=3:1 on the primaryContainer backdrop.
    val soil = if (isDark) scheme.onSurfaceVariant.copy(alpha = 0.6f) else scheme.outline
    val plant = scheme.secondary
    val bud = if (isDark) scheme.primaryContainer else CalmMintLight

    Canvas(modifier = modifier.size(size).semantics { contentDescription = description }) {
        val w = this.size.width
        val h = this.size.height
        val baseY = h * 0.86f
        val cx = w / 2f

        drawOval(soil, Offset(cx - w * 0.3f, baseY - h * 0.05f), Size(w * 0.6f, h * 0.1f))

        val stemH = h * 0.62f * p
        val topY = baseY - stemH
        drawLine(plant, Offset(cx, baseY), Offset(cx, topY), strokeWidth = w * 0.045f, cap = StrokeCap.Round)

        listOf(0.30f to 1f, 0.55f to -1f, 0.80f to 1f).forEachIndexed { i, (thr, dir) ->
            val t = ((p - thr) / 0.2f).coerceIn(0f, 1f)
            if (t > 0f) leaf(Offset(cx, baseY - stemH * (0.35f + 0.2f * i)), dir, w * 0.22f * t, plant)
        }
        // Tiny bud at the top once the plant is fully grown.
        val bloom = ((p - 0.9f) / 0.1f).coerceIn(0f, 1f)
        if (bloom > 0f) {
            drawCircle(bud, w * 0.07f * bloom, Offset(cx, topY))
            drawCircle(plant, w * 0.07f * bloom, Offset(cx, topY), style = Stroke(width = w * 0.02f))
        }
    }
}

private fun DrawScope.leaf(origin: Offset, dir: Float, len: Float, color: Color) {
    val path = Path().apply {
        moveTo(origin.x, origin.y)
        quadraticTo(origin.x + dir * len * 0.6f, origin.y - len * 0.95f, origin.x + dir * len, origin.y - len * 0.3f)
        quadraticTo(origin.x + dir * len * 0.4f, origin.y + len * 0.1f, origin.x, origin.y)
        close()
    }
    drawPath(path, color)
}
