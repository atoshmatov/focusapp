package uz.toshmatov.focus.feature.focus

import uz.toshmatov.focus.core.navigation.AppRoute
import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.CalmSecondaryButton
import uz.toshmatov.focus.core.design.components.CalmTextButton
import uz.toshmatov.focus.core.design.components.FocusBackButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusIconButton
import uz.toshmatov.focus.core.design.components.FocusDialog
import uz.toshmatov.focus.core.design.components.MahallaBuilding
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.theme.warningColor
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.rememberSessionSoundStrings
import uz.toshmatov.focus.core.localization.buildingDescription
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.TimingConfidence
import uz.toshmatov.focus.feature.focus.mvi.ActiveTimerEffect
import uz.toshmatov.focus.feature.focus.mvi.ActiveTimerIntent
import uz.toshmatov.focus.feature.focus.mvi.ActiveTimerUiState

@Composable
fun ActiveTimerRoute(
    onNavigate: (AppRoute) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: ActiveTimerViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is ActiveTimerEffect.NavigateTo -> onNavigate(effect.route)
            }
        }
    }

    ActiveTimerScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun ActiveTimerScreen(
    state: ActiveTimerUiState,
    onIntent: (ActiveTimerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val session = state.session

    if (session == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(scheme.background)
                .statusBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.noActiveSession,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = scheme.onBackground
            )
            Spacer(modifier = Modifier.height(16.dp))
            CalmPrimaryButton(
                text = strings.backToDashboard,
                onClick = { onIntent(ActiveTimerIntent.MinimizeTimer) }
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top action bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FocusBackButton(onClick = { onIntent(ActiveTimerIntent.MinimizeTimer) })

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Focus sound on/off for this session only (shown when a sound is chosen and this is a focus phase).
                if (state.focusSoundAvailable && session.phase == SessionPhase.FOCUS) {
                    val soundStrings = rememberSessionSoundStrings()
                    FocusIconButton(
                        icon = if (state.focusSoundMuted) FocusIcons.VolumeOff else FocusIcons.Volume,
                        contentDescription = if (state.focusSoundMuted) soundStrings.unmute else soundStrings.mute,
                        onClick = { onIntent(ActiveTimerIntent.ToggleFocusSoundMute) },
                        tint = if (state.focusSoundMuted) scheme.onSurfaceVariant else scheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                val badgeShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .clip(badgeShape)
                        .background(scheme.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = FocusIcons.Shield,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.protectionActive,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = scheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // Clock jump warning if detected
        if (session.timingConfidence == TimingConfidence.ESTIMATED_AFTER_CLOCK_JUMP) {
            FocusCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = warningColor().copy(alpha = 0.15f),
                borderColor = warningColor().copy(alpha = 0.4f),
                contentPadding = 12.dp
            ) {
                Text(
                    text = strings.clockAdjustedNotice,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = scheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        // Hero: the tea house rises with the session; digits come second.
        val progress = if (session.plannedDurationMs > 0) {
            ((session.plannedDurationMs - state.remainingMs).toFloat() /
                session.plannedDurationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f
        val minutesLeft = ((state.remainingMs + 59_999L) / 60_000L).toInt()
        val totalSeconds = state.remainingMs.coerceAtLeast(0L) / 1000
        val formattedTime = formatClock(totalSeconds)
        val running = session.status == SessionStatus.RUNNING

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth(0.82f)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(scheme.primaryContainer)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                MahallaBuilding(
                    type = BuildingType.forMinutes((session.plannedDurationMs / 60_000L).toInt()),
                    progress = progress,
                    contentDescription = strings.buildingDescription(
                        BuildingType.forMinutes((session.plannedDurationMs / 60_000L).toInt())
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = formattedTime,
                style = FocusTextStyles.TimerDisplay.copy(color = scheme.onBackground)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = when {
                    !running -> strings.pausedNotice
                    minutesLeft <= 1 -> strings.teaReadyAlmost
                    else -> strings.teaReadyInMinutes.replace("{n}", minutesLeft.toString())
                },
                style = FocusTextStyles.TimerCaption.copy(color = scheme.onSurfaceVariant),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            if (running) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.runningQuote,
                    style = FocusTextStyles.Quote.copy(
                        color = scheme.onSurfaceVariant.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // Bottom Controls
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (session.status == SessionStatus.RUNNING) {
                CalmSecondaryButton(
                    text = strings.pause,
                    onClick = { onIntent(ActiveTimerIntent.PauseSession) },
                    icon = FocusIcons.Pause,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (session.status == SessionStatus.PAUSED) {
                CalmPrimaryButton(
                    text = strings.resume,
                    onClick = { onIntent(ActiveTimerIntent.ResumeSession) },
                    icon = FocusIcons.Play,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CalmTextButton(
                    text = strings.stop,
                    onClick = { onIntent(ActiveTimerIntent.FinishSessionEarly) },
                    color = scheme.primary
                )

                CalmTextButton(
                    text = strings.discardSession,
                    onClick = { onIntent(ActiveTimerIntent.RequestDiscard) },
                    color = scheme.error.copy(alpha = 0.85f)
                )
            }
        }
    }

    if (state.showDiscardDialog) {
        FocusDialog(
            onDismissRequest = { onIntent(ActiveTimerIntent.DismissDiscardDialog) },
            title = strings.discardSessionTitle,
            message = strings.discardSessionMessage,
            confirmText = strings.discardSession,
            dismissText = strings.cancel,
            icon = FocusIcons.Trash,
            isDestructive = true,
            onConfirm = { onIntent(ActiveTimerIntent.ConfirmDiscard) },
            onDismiss = { onIntent(ActiveTimerIntent.DismissDiscardDialog) }
        )
    }
}

private fun formatClock(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val sec = totalSeconds % 60
    val mm = m.toString().padStart(2, '0')
    val ss = sec.toString().padStart(2, '0')
    return if (h > 0) "$h:$mm:$ss" else "$mm:$ss"
}
