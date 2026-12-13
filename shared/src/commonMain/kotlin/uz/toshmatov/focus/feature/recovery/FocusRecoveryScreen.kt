package uz.toshmatov.focus.feature.recovery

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.CalmSecondaryButton
import uz.toshmatov.focus.core.design.components.CalmTextButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.feature.recovery.mvi.RecoveryEffect
import uz.toshmatov.focus.feature.recovery.mvi.RecoveryIntent
import uz.toshmatov.focus.feature.recovery.mvi.RecoveryUiState

@Composable
fun FocusRecoveryRoute(
    onNavigate: (AppRoute) -> Unit
) {
    val viewModel: RecoveryViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is RecoveryEffect.NavigateTo -> onNavigate(effect.route)
            }
        }
    }

    FocusRecoveryScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun FocusRecoveryScreen(
    state: RecoveryUiState,
    onIntent: (RecoveryIntent) -> Unit
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val session = state.session

    val elapsedMinutes = session?.let { (it.calculateElapsedMs(it.startedAtUtc) / 60_000L).toInt() } ?: 0
    val remainingMinutes = session?.let { (it.calculateRemainingMs(it.startedAtUtc) / 60_000L).toInt() } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Gentle Icon & Supportive Message
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = FocusIcons.Sparkle,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = strings.recoveryWelcome,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = scheme.onBackground
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = strings.recoveryMessage,
                style = FocusTextStyles.ComfortMessage.copy(
                    color = scheme.onSurfaceVariant,
                    lineHeight = 24.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // Summary Card
        FocusCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 20.dp,
            backgroundColor = scheme.surface
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$elapsedMinutes ${strings.minutesShort}",
                        style = FocusTextStyles.Stat.copy(
                            fontSize = 26.sp,
                            color = scheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.recoveryTimeSpent,
                        style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .padding(horizontal = 12.dp)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$remainingMinutes ${strings.minutesShort}",
                        style = FocusTextStyles.Stat.copy(
                            fontSize = 26.sp,
                            color = scheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.recoveryRemaining,
                        style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
                    )
                }
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CalmPrimaryButton(
                text = strings.continueSession,
                onClick = { onIntent(RecoveryIntent.ContinueSession) },
                icon = FocusIcons.Play,
                modifier = Modifier.fillMaxWidth()
            )

            CalmSecondaryButton(
                text = strings.restartSession,
                onClick = { onIntent(RecoveryIntent.RestartSession) },
                icon = FocusIcons.Refresh,
                modifier = Modifier.fillMaxWidth()
            )

            CalmTextButton(
                text = strings.endSession,
                onClick = { onIntent(RecoveryIntent.EndSession) },
                modifier = Modifier.fillMaxWidth(),
                color = scheme.onSurfaceVariant
            )
        }
    }
}
