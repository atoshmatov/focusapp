package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Custom tactile pill toggle switch for FocusFlow.
 * Provides a crisp, organic physical feel with spring physics,
 * pure circle thumb, and zero default platform ripple leakage.
 */
@Composable
fun FocusSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val trackWidth = 46.dp
    val trackHeight = 26.dp
    val thumbSize = 22.dp
    val maxOffset = trackWidth - thumbSize - 2.dp

    val trackColor by animateColorAsState(
        targetValue = if (checked) scheme.primary else scheme.outlineVariant.copy(alpha = 0.5f),
        animationSpec = tween(durationMillis = 180),
        label = "switch-track-color"
    )

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) maxOffset else 2.dp,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "switch-thumb-offset"
    )

    Box(
        modifier = modifier
            .width(trackWidth)
            .height(trackHeight)
            .clip(CircleShape)
            .background(trackColor)
            .border(
                width = 1.dp,
                color = if (checked) Color.Transparent else scheme.outline.copy(alpha = 0.3f),
                shape = CircleShape
            )
            .softClickable(
                onClick = { onCheckedChange(!checked) },
                shape = CircleShape,
                pressedScale = 0.94f,
                enabled = enabled
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
