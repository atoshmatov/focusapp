package uz.toshmatov.focus.core.brand

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.design.theme.LocalFocusFonts
import uz.toshmatov.focus.core.localization.rememberBrandStrings

/** Whether [TomatreeMark] plays its sprout-growing entrance. */
enum class GrowthAnimation { None, Grow }

/**
 * Accessibility switch. When true every [GrowthAnimation.Grow] snaps to its final frame.
 * (On Android, Compose also collapses all tweens/springs when the system animator scale is 0.)
 */
val LocalReduceMotion = compositionLocalOf { false }

// Mark geometry lives in the 1024 coordinate space of assets/brand/tomatree_icon.svg (same data as
// ic_launcher_foreground.xml). Only the tomato + sprout is cropped out: no background square.
private const val SrcX = 200f
private const val SrcY = 160f
private const val SrcW = 624f
private const val SrcH = 700f

private val TomatoPath: Path by lazy {
    PathParser().parsePathString(
        "M512,400C690,372 806,470 806,612C806,760 678,842 512,842C346,842 218,760 218,612C218,470 334,372 512,400Z"
    ).toPath()
}
private val HighlightPath: Path by lazy { PathParser().parsePathString("M308,560C318,500 366,460 420,450").toPath() }
private val CalyxLeft: Path by lazy { PathParser().parsePathString("M512,402C478,420 440,424 404,410C432,448 474,462 512,456Z").toPath() }
private val CalyxRight: Path by lazy { PathParser().parsePathString("M512,402C546,420 584,424 620,410C592,448 550,462 512,456Z").toPath() }
private val CalyxCenter: Path by lazy { PathParser().parsePathString("M512,440C486,470 482,508 498,540C520,516 528,476 512,440Z").toPath() }

/** Bottom-to-top, so a growing [PathMeasure] segment looks like the stem rising out of the calyx. */
private val StemPath: Path by lazy { PathParser().parsePathString("M512,410C514,360 510,320 512,284").toPath() }
private val LeafLeft: Path by lazy { PathParser().parsePathString("M512,330C512,252 454,206 376,200C376,280 432,334 512,330Z").toPath() }
private val LeafRight: Path by lazy { PathParser().parsePathString("M512,296C512,222 568,176 646,170C646,246 590,298 512,296Z").toPath() }
private val LeafVein: Path by lazy { PathParser().parsePathString("M500,320C452,286 424,252 408,230").toPath() }

private val LeftLeafBase = Offset(512f, 330f)
private val RightLeafBase = Offset(512f, 296f)
private val TomatoCenter = Offset(512f, 630f)
private val MarkCenter = Offset(512f, 500f)

private val TomatoBrush = Brush.radialGradient(
    0f to Color(0xFFFF9A78), 0.55f to Color(0xFFF0603F), 1f to Color(0xFFC93F2E),
    center = Offset(441f, 533f), radius = 430f
)
private val CalyxBrush = Brush.linearGradient(
    0f to Color(0xFF6FBF93), 1f to Color(0xFF3F8F69), start = Offset(0f, 402f), end = Offset(0f, 540f)
)
private val LeafLeftBrush = Brush.linearGradient(
    0f to Color(0xFFE4F8EC), 1f to Color(0xFF7CC4A0), start = Offset(376f, 200f), end = Offset(512f, 330f)
)
private val LeafRightBrush = Brush.linearGradient(
    0f to Color(0xFFBFEAD1), 1f to Color(0xFF4FA37C), start = Offset(512f, 170f), end = Offset(646f, 296f)
)
private val StemColor = Color(0xFFE8F7EE)
private val Sheen = Color.White.copy(alpha = 0.45f)

/** Normalised animation state: every field runs 0 -> 1 ([breath] is a 0 -> 1 -> 0 pulse). */
private class GrowState(grow: Boolean) {
    val tomato = Animatable(if (grow) 0f else 1f)
    val stem = Animatable(if (grow) 0f else 1f)
    val leafLeft = Animatable(if (grow) 0f else 1f)
    val leafRight = Animatable(if (grow) 0f else 1f)
    val breath = Animatable(0f)

    /** Roughly 1.2 s: tomato springs in, stem rises, leaves unfurl one after the other, a soft breath at the end. */
    suspend fun play() = coroutineScope {
        launch { tomato.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 220f)) }
        launch { delay(180); stem.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
        launch { delay(420); leafLeft.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 320f)) }
        launch { delay(540); leafRight.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 320f)) }
        launch {
            delay(800)
            breath.animateTo(1f, tween(190, easing = FastOutSlowInEasing))
            breath.animateTo(0f, tween(210, easing = FastOutSlowInEasing))
        }
    }
}

/**
 * The Tomatree mark (tomato with a sprout), drawn with Canvas so it scales crisply and needs no bitmap.
 *
 * @param size height/width of the square box the mark is centred in.
 * @param animate [GrowthAnimation.Grow] plays the entrance once per [replayKey] (change the key to replay it).
 * @param onGrown not used by callers that only decorate; reserved for sequencing, called when the entrance ends.
 */
@Composable
fun TomatreeMark(
    size: Dp = 96.dp,
    modifier: Modifier = Modifier,
    animate: GrowthAnimation = GrowthAnimation.None,
    replayKey: Any? = Unit,
    onGrown: (() -> Unit)? = null
) {
    val grow = animate == GrowthAnimation.Grow && !LocalReduceMotion.current
    val state = remember(replayKey, grow) { GrowState(grow) }
    LaunchedEffect(state) {
        if (grow) {
            state.play()
            onGrown?.invoke()
        }
    }
    val description = AppBrand.APP_NAME
    Canvas(modifier = modifier.size(size).semantics { contentDescription = description }) {
        drawMark(
            tomato = state.tomato.value,
            stem = state.stem.value,
            leafLeft = state.leafLeft.value,
            leafRight = state.leafRight.value,
            breath = state.breath.value
        )
    }
}

private fun DrawScope.drawMark(tomato: Float, stem: Float, leafLeft: Float, leafRight: Float, breath: Float) {
    val s = this.size.height / SrcH
    withTransform({
        translate(left = (this.size.width - SrcW * s) / 2f, top = 0f)
        scale(s, s, pivot = Offset.Zero)
        translate(left = -SrcX, top = -SrcY)
    }) {
        scale(1f + 0.035f * breath, pivot = MarkCenter) {
            // Tomato: scales up from 55% and fades in through draw alpha (no offscreen layer).
            val a = tomato.coerceIn(0f, 1f)
            if (a > 0f) {
                scale(0.55f + 0.45f * tomato, pivot = TomatoCenter) {
                    drawPath(TomatoPath, TomatoBrush, alpha = a)
                    drawPath(HighlightPath, Sheen.copy(alpha = 0.45f * a), style = Stroke(26f, cap = StrokeCap.Round))
                    drawPath(CalyxLeft, CalyxBrush, alpha = a)
                    drawPath(CalyxRight, CalyxBrush, alpha = a)
                    drawPath(CalyxCenter, CalyxBrush, alpha = 0.95f * a)
                }
            }
            drawStem(stem)
            drawLeaf(LeafRight, LeafRightBrush, RightLeafBase, progress = leafRight, openDegrees = -38f)
            drawLeaf(LeafLeft, LeafLeftBrush, LeftLeafBase, progress = leafLeft, openDegrees = 38f, vein = true)
        }
    }
}

private fun DrawScope.drawStem(progress: Float) {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.001f) return
    val style = Stroke(22f, cap = StrokeCap.Round)
    if (p >= 0.999f) {
        drawPath(StemPath, StemColor, style = style)
    } else {
        val measure = PathMeasure().apply { setPath(StemPath, false) }
        val part = Path()
        measure.getSegment(0f, measure.length * p, part, true)
        drawPath(part, StemColor, style = style)
    }
}

/** A leaf unfolds around the point where it meets the stem: starts small and folded towards the stem. */
private fun DrawScope.drawLeaf(path: Path, brush: Brush, base: Offset, progress: Float, openDegrees: Float, vein: Boolean = false) {
    if (progress <= 0.001f) return
    val fold = (1f - progress) * openDegrees
    withTransform({
        rotate(fold, pivot = base)
        scale(progress, pivot = base)
    }) {
        drawPath(path, brush)
        if (vein) drawPath(LeafVein, Sheen, style = Stroke(8f, cap = StrokeCap.Round))
    }
}

/** "Tomatree" in the serif title face with the tagline underneath. */
@Composable
fun TomatreeWordmark(
    modifier: Modifier = Modifier,
    tagline: String? = rememberBrandStrings().tagline,
    nameColor: Color = MaterialTheme.colorScheme.onBackground,
    taglineColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    nameSize: TextUnit = 34.sp
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = AppBrand.APP_NAME,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = LocalFocusFonts.current.lora,
                fontWeight = FontWeight.SemiBold,
                fontSize = nameSize,
                letterSpacing = 0.4.sp
            ),
            color = nameColor,
            textAlign = TextAlign.Center
        )
        if (tagline != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = taglineColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
