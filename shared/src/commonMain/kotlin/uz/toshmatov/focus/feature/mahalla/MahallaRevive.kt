package uz.toshmatov.focus.feature.mahalla

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import uz.toshmatov.focus.core.design.components.SeededRandom
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.decay

private val ConfettiColors = listOf(
    Color(0xFFD65A48), Color(0xFFE8B64C), Color(0xFF45A59C), Color(0xFF5A82C4), Color(0xFFF2C4CE), Color(0xFF86B35F)
)

/** The mahalla just came back to life: a warm glow and a one-off shower of confetti. Plays once, then calls [onDone]. */
@Composable
fun MahallaReviveBurst(onDone: () -> Unit, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(REVIVE_MS, easing = LinearEasing))
        onDone()
    }
    val pieces = remember {
        val r = SeededRandom(2026)
        List(54) { Piece(r.nextInt(1000) / 1000f, r.nextInt(1000) / 1000f, r.nextInt(360).toFloat(), r.nextInt(6)) }
    }
    Canvas(modifier) {
        val t = progress.value
        // Glow: blooms from the middle, then fades.
        val glow = sin(t * PI.toFloat()).coerceAtLeast(0f)
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0xFFFFCB75).copy(alpha = 0.55f * glow), Color.Transparent),
                center = center, radius = size.maxDimension * (0.35f + 0.5f * t)
            ),
            radius = size.maxDimension, center = center
        )
        val d = density
        pieces.forEach { p ->
            val fall = (t * (0.7f + 0.6f * p.speed) + p.x * 0.15f)
            val x = p.x * size.width + sin((t * 5f + p.x * 9f)) * 14f * d
            val y = -20f * d + fall * (size.height * 0.95f) * (0.8f + 0.4f * p.speed)
            val alpha = (1f - ((t - 0.75f) / 0.25f).coerceIn(0f, 1f))
            rotate(p.angle + t * 540f * (if (p.index % 2 == 0) 1f else -1f), Offset(x, y)) {
                drawRect(
                    ConfettiColors[p.index % ConfettiColors.size].copy(alpha = alpha),
                    Offset(x - 3.5f * d, y - 2f * d), Size(7f * d, 4f * d)
                )
            }
        }
    }
}

private class Piece(val x: Float, val speed: Float, val angle: Float, val index: Int)

private const val REVIVE_MS = 2600

/** Card over the map: the warm "we missed you" while run-down, the happy line right after the revival. */
@Composable
internal fun MahallaDecayNote(revived: Boolean, modifier: Modifier = Modifier) {
    val texts = LocalStrings.current.decay
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(scheme.surface.copy(alpha = 0.92f))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (revived) texts.revivedTitle else texts.missYouTitle,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = scheme.onSurface),
            textAlign = TextAlign.Center
        )
        Text(
            text = if (revived) texts.revivedBody else texts.missYouBody,
            style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant),
            textAlign = TextAlign.Center
        )
    }
}
