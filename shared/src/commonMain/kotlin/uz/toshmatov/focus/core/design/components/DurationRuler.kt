package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.localization.LocalStrings
import kotlin.math.roundToInt

private val RulerHeight = 72.dp
private val StepWidth = 16.dp

/**
 * Horizontal ruler-style duration picker. The scale scrolls under a fixed centre indicator and snaps
 * to the nearest [step]. Ticks: minor every [step], major (with label) every 15 minutes.
 *
 * [minutes] is the source of truth: when it changes from outside (e.g. a preset chip) the ruler
 * animates to it; when the user scrolls, [onMinutesChange] is called for every step crossed.
 */
@Composable
fun DurationRuler(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 5..120,
    step: Int = 5,
    enabled: Boolean = true,
    hapticsEnabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    val stepCount = (range.last - range.first) / step + 1
    val stepPx = with(density) { StepWidth.toPx() }

    fun indexOf(value: Int): Int =
        ((value - range.first).toFloat() / step).roundToInt().coerceIn(0, stepCount - 1)

    val currentOnChange by rememberUpdatedState(onMinutesChange)
    val currentHaptics by rememberUpdatedState(hapticsEnabled)
    val programmatic = remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(RulerHeight)
            .alpha(if (enabled) 1f else 0.5f)
            .clearAndSetSemantics {
                contentDescription = strings.taskDuration
                stateDescription = "$minutes ${strings.minutesShort}"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = minutes.coerceIn(range.first, range.last).toFloat(),
                    range = range.first.toFloat()..range.last.toFloat(),
                    steps = (stepCount - 2).coerceAtLeast(0)
                )
                if (enabled) {
                    setProgress { target ->
                        val idx = indexOf(target.roundToInt())
                        currentOnChange(range.first + idx * step)
                        true
                    }
                }
            }
    ) {
        // Spacers on both ends let the first/last tick reach the centre without contentPadding.
        val edgeWidth = maxWidth / 2 - StepWidth / 2
        val edgePx = with(density) { edgeWidth.toPx() }

        // Deliberately not rememberLazyListState: its saved scroll offset is relative to the old
        // edge spacer width and would shift the value after rotation/resize. [minutes] is the
        // source of truth, so the position is rebuilt from it whenever the geometry changes.
        val state = remember(edgePx, stepPx) {
            LazyListState(
                firstVisibleItemIndex = 0,
                firstVisibleItemScrollOffset = (indexOf(minutes) * stepPx).roundToInt()
            )
        }

        // Absolute scroll distance (px) from "first tick centred".
        fun scrollPx(): Float {
            val first = state.firstVisibleItemIndex
            val offset = state.firstVisibleItemScrollOffset
            return if (first == 0) offset.toFloat() else edgePx + (first - 1) * stepPx + offset
        }

        val centeredIndex by remember(edgePx, stepPx, stepCount) {
            derivedStateOf { (scrollPx() / stepPx).roundToInt().coerceIn(0, stepCount - 1) }
        }

        // User scroll -> report each step crossed (+ light haptic).
        LaunchedEffect(state, stepCount, step, range.first) {
            var last = centeredIndex
            snapshotFlow { centeredIndex }.collect { idx ->
                if (idx != last) {
                    last = idx
                    if (!programmatic.value) {
                        if (currentHaptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnChange(range.first + idx * step)
                    }
                }
            }
        }

        // External change (chip, accessibility action) -> animate the scale to it.
        LaunchedEffect(minutes) {
            val target = indexOf(minutes)
            if (!state.isScrollInProgress && target != centeredIndex) {
                programmatic.value = true
                try {
                    state.animateScrollBy(
                        value = target * stepPx - scrollPx(),
                        animationSpec = tween(durationMillis = 280)
                    )
                } finally {
                    programmatic.value = false
                }
            }
        }

        val tickColor = scheme.onSurfaceVariant
        val labelStyle = MaterialTheme.typography.labelSmall.copy(
            color = scheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            fontFeatureSettings = "tnum"
        )

        LazyRow(
            state = state,
            flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Center),
            userScrollEnabled = enabled,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.16f to Color.Black,
                            0.84f to Color.Black,
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        ) {
            item(key = "lead") { Box(Modifier.width(edgeWidth).fillMaxHeight()) }
            items(count = stepCount, key = { it }) { idx ->
                val value = range.first + idx * step
                val major = value % 15 == 0
                Box(modifier = Modifier.width(StepWidth).fillMaxHeight()) {
                    Canvas(Modifier.fillMaxSize()) {
                        val tickHeight = (if (major) 28.dp else 16.dp).toPx()
                        val top = 8.dp.toPx()
                        drawLine(
                            color = tickColor,
                            start = Offset(size.width / 2, top),
                            end = Offset(size.width / 2, top + tickHeight),
                            strokeWidth = (if (major) 2.dp else 1.5.dp).toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    if (major) {
                        Text(
                            text = value.toString(),
                            style = labelStyle,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .wrapContentWidth(unbounded = true)
                                .padding(bottom = 6.dp)
                        )
                    }
                }
            }
            item(key = "trail") { Box(Modifier.width(edgeWidth).fillMaxHeight()) }
        }

        // Fixed centre pointer.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
                .width(3.dp)
                .height(40.dp)
                .clip(CircleShape)
                .background(scheme.primary)
        )
    }
}
