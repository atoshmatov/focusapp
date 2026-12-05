package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.theme.CalmMint
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.SessionStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium Arch-Gauge Timer with Clock Dial Ticks & Session Indicators.
 * Faithfully mirrors the reference design: open 270-degree arch arc,
 * elegant radial tick marks, bold typography, cycle dots, and status indicator.
 */
@Composable
fun CircularTimer(
    remainingMs: Long,
    totalDurationMs: Long,
    status: SessionStatus,
    modifier: Modifier = Modifier,
    size: Dp = 270.dp,
    strokeWidth: Dp = 14.dp,
    activeColor: Color = CalmMint,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    completedCycles: Int = 1,
    onTimeClick: (() -> Unit)? = null
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    val progress = if (totalDurationMs > 0) {
        ((totalDurationMs - remainingMs).toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 400),
        label = "archProgress"
    )

    val totalSeconds = remainingMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val formattedTime = if (hours > 0) {
        "${hours}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }

    val statusLabel = when (status) {
        SessionStatus.READY -> strings.readyToBegin
        SessionStatus.RUNNING -> strings.inTheFlow
        SessionStatus.PAUSED -> strings.pausedGently
        SessionStatus.COMPLETED -> strings.sessionComplete
        SessionStatus.ENDED_EARLY -> strings.stop
        SessionStatus.DISCARDED -> strings.cancel
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val diameter = size.toPx() - strokePx
            val radius = diameter / 2f
            val center = Offset(size.toPx() / 2f, size.toPx() / 2f)

            // 1. Open 270-degree Arch Track (Starts at 135°, sweeps 270°)
            val startAngle = 135f
            val totalSweepAngle = 270f

            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = totalSweepAngle,
                useCenter = false,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round
                )
            )

            // 2. Active Progress Arc
            val sweep = animatedProgress * totalSweepAngle
            if (sweep > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Round
                    )
                )
            }

            // 3. Dial Tick Marks (Radial ticks inset from the arch)
            val tickRadius = radius - 16.dp.toPx()
            val tickLength = 6.dp.toPx()
            val tickCount = 18 // ticks every 15 degrees over the 270-degree span
            val tickColor = scheme.onSurfaceVariant.copy(alpha = 0.35f)

            for (i in 0..tickCount) {
                val angleDeg = startAngle + (i.toFloat() / tickCount) * totalSweepAngle
                val angleRad = (angleDeg * PI / 180f).toFloat()

                val outerX = center.x + tickRadius * cos(angleRad)
                val outerY = center.y + tickRadius * sin(angleRad)
                val innerX = center.x + (tickRadius - tickLength) * cos(angleRad)
                val innerY = center.y + (tickRadius - tickLength) * sin(angleRad)

                drawLine(
                    color = tickColor,
                    start = Offset(innerX, innerY),
                    end = Offset(outerX, outerY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Center Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            // Mini Timer Glyph
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(scheme.primaryContainer.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Timer,
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.size(15.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            // Bold Pristine Digital Digits (Tap to customize duration when ready)
            val timeModifier = if (onTimeClick != null && status == SessionStatus.READY) {
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .softClickable(
                        onClick = onTimeClick,
                        shape = RoundedCornerShape(12.dp),
                        pressedScale = 0.95f
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            } else {
                Modifier
            }

            Text(
                text = formattedTime,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 54.sp,
                    letterSpacing = (-1.5).sp,
                    color = scheme.onBackground
                ),
                modifier = timeModifier
            )

            Spacer(Modifier.height(8.dp))

            // Cycle Dots (4 Pomodoro cycle dots)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..4) {
                    val isCycleActive = i <= completedCycles
                    Box(
                        modifier = Modifier
                            .size(if (isCycleActive) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (isCycleActive) activeColor else scheme.outlineVariant)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Status Label
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = scheme.onSurfaceVariant
                )
            )
        }
    }
}
