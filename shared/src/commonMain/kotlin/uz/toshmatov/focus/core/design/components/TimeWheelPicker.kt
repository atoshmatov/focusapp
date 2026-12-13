package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import kotlin.math.roundToInt

private val WheelItemHeight = 40.dp
private const val VisibleRows = 3
private val WheelWidth = 72.dp

private const val HoursCount = 24
private const val MinutesCount = 60

/** Number of rows on the minute wheel: every minute, 00-59. */
fun minuteWheelCount(): Int = MinutesCount

/**
 * "HH:mm" -> (hour index, minute index); both indices are the values themselves (0..23, 0..59), so any
 * minute (07:42) is shown and kept exactly. Out-of-range parts are clamped; unparseable input falls back to 09:00.
 */
fun timeToWheelIndices(time: String): Pair<Int, Int> {
    val parts = time.split(":")
    val hour = (parts.getOrNull(0)?.toIntOrNull() ?: 9).coerceIn(0, HoursCount - 1)
    val minute = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, MinutesCount - 1)
    return hour to minute
}

/** (hour index, minute index) -> zero padded "HH:mm"; out-of-range indices are clamped. */
fun wheelIndicesToTime(hourIndex: Int, minuteIndex: Int): String {
    val h = hourIndex.coerceIn(0, HoursCount - 1)
    val m = minuteIndex.coerceIn(0, MinutesCount - 1)
    return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
}

/**
 * Two vertical snap wheels (hours 00-23, minutes 00-59, one row per minute) for a "HH:mm" value. The row in the
 * middle is the selection. [time] is the source of truth: when it changes from outside (a preset chip) the
 * wheels animate to it; when the user scrolls, [onTimeChange] fires for every row crossed (with a light haptic).
 */
@Composable
fun TimeWheelPicker(
    time: String,
    onTimeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hapticsEnabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val currentTime by rememberUpdatedState(time)
    val currentOnChange by rememberUpdatedState(onTimeChange)
    val currentHaptics by rememberUpdatedState(hapticsEnabled)

    Box(
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center
    ) {
        // Highlight band behind the selected row.
        Box(
            modifier = Modifier
                .width(WheelWidth * 2 + 28.dp)
                .height(WheelItemHeight)
                .background(scheme.primary.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Wheel(
                count = HoursCount,
                selectedIndex = timeToWheelIndices(time).first,
                enabled = enabled,
                onIndexChange = { idx ->
                    if (currentHaptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    currentOnChange(wheelIndicesToTime(idx, timeToWheelIndices(currentTime).second))
                }
            )
            Text(
                text = ":",
                style = FocusTextStyles.Stat.copy(color = scheme.primary),
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.Center
            )
            Wheel(
                count = minuteWheelCount(),
                selectedIndex = timeToWheelIndices(time).second,
                enabled = enabled,
                onIndexChange = { idx ->
                    if (currentHaptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    currentOnChange(wheelIndicesToTime(timeToWheelIndices(currentTime).first, idx))
                }
            )
        }
    }
}

@Composable
private fun Wheel(
    count: Int,
    selectedIndex: Int,
    enabled: Boolean,
    onIndexChange: (Int) -> Unit,
    label: (Int) -> String = { it.toString().padStart(2, '0') }
) {
    val scheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val itemPx = with(density) { WheelItemHeight.toPx() }
    val currentOnChange by rememberUpdatedState(onIndexChange)

    // Not rememberLazyListState: [selectedIndex] is the source of truth and rebuilds the position.
    val state = remember { LazyListState(firstVisibleItemIndex = selectedIndex) }
    val programmatic = remember { booleanArrayOf(false) }

    val centeredIndex by remember(itemPx, count) {
        derivedStateOf {
            ((state.firstVisibleItemIndex * itemPx + state.firstVisibleItemScrollOffset) / itemPx)
                .roundToInt().coerceIn(0, count - 1)
        }
    }

    // User scroll -> report each row crossed.
    LaunchedEffect(state) {
        var last = centeredIndex
        snapshotFlow { centeredIndex }.collect { idx ->
            if (idx != last) {
                last = idx
                if (!programmatic[0]) currentOnChange(idx)
            }
        }
    }

    // External change (chip) -> animate the wheel to it.
    LaunchedEffect(selectedIndex) {
        if (!state.isScrollInProgress && selectedIndex != centeredIndex) {
            programmatic[0] = true
            try {
                state.animateScrollToItem(selectedIndex)
            } finally {
                programmatic[0] = false
            }
        }
    }

    LazyColumn(
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start),
        userScrollEnabled = enabled,
        contentPadding = PaddingValues(vertical = WheelItemHeight * (VisibleRows / 2)),
        modifier = Modifier
            .width(WheelWidth)
            .height(WheelItemHeight * VisibleRows)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.3f to Color.Black,
                        0.7f to Color.Black,
                        1f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
    ) {
        items(count = count, key = { it }) { idx ->
            val selected = idx == centeredIndex
            Box(
                modifier = Modifier.fillMaxWidth().height(WheelItemHeight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(idx),
                    style = FocusTextStyles.Stat.copy(
                        color = if (selected) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.graphicsLayer {
                        val s = if (selected) 1f else 0.78f
                        scaleX = s; scaleY = s
                    }
                )
            }
        }
    }
}
