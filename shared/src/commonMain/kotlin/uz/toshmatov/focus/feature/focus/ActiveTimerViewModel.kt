package uz.toshmatov.focus.feature.focus

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.core.navigation.Screen
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.focus.mvi.ActiveTimerEffect
import uz.toshmatov.focus.feature.focus.mvi.ActiveTimerIntent
import uz.toshmatov.focus.feature.focus.mvi.ActiveTimerUiState
import kotlin.time.Duration.Companion.milliseconds

class ActiveTimerViewModel(
    private val timerEngine: TimerEngine,
    private val sessionRepository: SessionRepository
) : MviViewModel<ActiveTimerUiState, ActiveTimerIntent, ActiveTimerEffect>(ActiveTimerUiState()) {

    init {
        observeActiveSession()
        startTicker()
    }

    private fun observeActiveSession() {
        viewModelScope.launch {
            sessionRepository.observeActiveSession().collect { session ->
                if (session != null) {
                    val remaining = session.calculateRemainingMs(session.startedAtUtc)
                    updateState {
                        copy(
                            session = session,
                            remainingMs = remaining
                        )
                    }
                }
            }
        }
    }

    private fun startTicker() {
        viewModelScope.launch {
            while (true) {
                val current = currentState.session
                if (current != null && current.status == SessionStatus.RUNNING) {
                    val updatedRemaining = timerEngine.onTick()
                    updateState { copy(remainingMs = updatedRemaining) }
                    if (updatedRemaining <= 0L) {
                        timerEngine.endSessionEarly()
                        sendEffect(ActiveTimerEffect.NavigateTo(Screen.SessionComplete.route))
                        break
                    }
                }
                delay(1000L.milliseconds)
            }
        }
    }

    override fun onIntent(intent: ActiveTimerIntent) {
        when (intent) {
            is ActiveTimerIntent.Tick -> {
                val rem = timerEngine.onTick()
                updateState { copy(remainingMs = rem) }
            }
            is ActiveTimerIntent.PauseSession -> {
                viewModelScope.launch { timerEngine.pauseSession() }
            }
            is ActiveTimerIntent.ResumeSession -> {
                viewModelScope.launch { timerEngine.resumeSession() }
            }
            is ActiveTimerIntent.FinishSessionEarly -> {
                viewModelScope.launch {
                    timerEngine.endSessionEarly()
                    sendEffect(ActiveTimerEffect.NavigateTo(Screen.SessionComplete.route))
                }
            }
            is ActiveTimerIntent.RequestDiscard -> {
                updateState { copy(showDiscardDialog = true) }
            }
            is ActiveTimerIntent.ConfirmDiscard -> {
                viewModelScope.launch {
                    timerEngine.discardSession()
                    updateState { copy(showDiscardDialog = false) }
                    sendEffect(ActiveTimerEffect.NavigateTo(Screen.Dashboard.route))
                }
            }
            is ActiveTimerIntent.DismissDiscardDialog -> {
                updateState { copy(showDiscardDialog = false) }
            }
            is ActiveTimerIntent.MinimizeTimer -> {
                sendEffect(ActiveTimerEffect.NavigateTo(Screen.Dashboard.route))
            }
        }
    }
}
