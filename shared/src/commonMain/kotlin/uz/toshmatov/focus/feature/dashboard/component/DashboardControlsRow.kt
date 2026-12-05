package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun DashboardControlsRow(
    isRunning: Boolean,
    isPausable: Boolean,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onCompleteSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top
    ) {
        // 1. Reset / Restart Button (Qayta boshlash)
        val resetShape = CircleShape
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(88.dp)
        ) {
            Box(
                modifier = Modifier.height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(resetShape)
                        .background(if (isPausable) scheme.secondaryContainer else scheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(1.dp, if (isPausable) scheme.outline else scheme.outline.copy(alpha = 0.3f), resetShape)
                        .softClickable(
                            onClick = onResetTimer,
                            shape = resetShape,
                            pressedScale = 0.90f,
                            enabled = isPausable
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FocusIcons.Refresh,
                        contentDescription = strings.resetTimer,
                        tint = if (isPausable) scheme.onSecondaryContainer else scheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.resetTimer,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isPausable) scheme.onSurfaceVariant else scheme.onSurfaceVariant.copy(alpha = 0.4f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 2. Main Play / Pause Button with optical center offset & ambient glow
        val playBtnShape = CircleShape
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(96.dp)
        ) {
            Box(
                modifier = Modifier.height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = playBtnShape,
                            ambientColor = scheme.primary.copy(alpha = 0.25f),
                            spotColor = scheme.primary.copy(alpha = 0.40f)
                        )
                        .clip(playBtnShape)
                        .background(scheme.primary)
                        .softClickable(
                            onClick = onToggleTimer,
                            shape = playBtnShape,
                            pressedScale = 0.92f
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRunning) FocusIcons.Pause else FocusIcons.Play,
                        contentDescription = if (isRunning) strings.pause else strings.startFocus,
                        tint = scheme.onPrimary,
                        modifier = Modifier
                            .size(30.dp)
                            .then(if (!isRunning) Modifier.offset(x = 1.5.dp) else Modifier)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isRunning) strings.pause else strings.startFocus,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 3. Skip / Complete Button (Stratis SkipNext icon)
        val skipShape = CircleShape
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(88.dp)
        ) {
            Box(
                modifier = Modifier.height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(skipShape)
                        .background(if (isPausable) scheme.secondaryContainer else scheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(1.dp, if (isPausable) scheme.outline else scheme.outline.copy(alpha = 0.3f), skipShape)
                        .softClickable(
                            onClick = onCompleteSession,
                            shape = skipShape,
                            pressedScale = 0.90f,
                            enabled = isPausable
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = FocusIcons.SkipNext,
                        contentDescription = strings.skipSession,
                        tint = if (isPausable) scheme.onSecondaryContainer else scheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.skipSession,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isPausable) scheme.onSurfaceVariant else scheme.onSurfaceVariant.copy(alpha = 0.4f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
        }
    }
}
