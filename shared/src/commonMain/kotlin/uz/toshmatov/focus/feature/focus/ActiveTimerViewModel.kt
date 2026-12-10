package uz.toshmatov.focus.feature.focus

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.core.navigation.Screen
import uz.toshmatov.focus.domain.model.FocusSession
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

    private var tickerJob: Job? = null
    private var trackedSession: FocusSession? = null

    init {
        observeActiveSession()
    }

    /**
     * Single owner of the on-screen ticker. This ViewModel is Activity-scoped (it outlives
     * navigation between screens), so the ticker must follow the *session*, not the ViewModel's
     * lifetime: every emitted session (re)starts it, and a null / non-running session stops it.
     */
    private fun observeActiveSession() {
        viewModelScope.launch {
            sessionRepository.observeActiveSession().collect { session ->
                val previous = trackedSession
                trackedSession = session
                tickerJob?.cancel()

                if (session == null) {
                    updateState { copy(session = null, remainingMs = 0L) }
                    // The session vanished because its time ran out (completed by the ticker or by
                    // another component): take the user to the completion screen exactly once.
                    if (previous != null &&
                        previous.status == SessionStatus.RUNNING &&
                        previous.calculateRemainingMs(timerEngine.clock.currentTimeUtcMillis()) <= 0L
                    ) {
                        sendEffect(ActiveTimerEffect.NavigateTo(Screen.SessionComplete.route))
                    }
                } else {
                    updateState {
                        copy(session = session, remainingMs = timerEngine.calculateRemainingMs(session))
                    }
                    if (session.status == SessionStatus.RUNNING) {
                        tickerJob = startTicker(session)
                    }
                }
            }
        }
    }

    private fun startTicker(session: FocusSession): Job = viewModelScope.launch {
        while (isActive) {
            timerEngine.onTick() // clock-jump detection only; remaining is derived from [session]
            val remaining = timerEngine.calculateRemainingMs(session)
            updateState { copy(remainingMs = remaining) }
            if (remaining <= 0L) {
                // Emits null from the repository; the collector above navigates to SessionComplete.
                timerEngine.completeSession()
                break
            }
            delay(1000L.milliseconds)
        }
    }

    override fun onIntent(intent: ActiveTimerIntent) {
        when (intent) {
            is ActiveTimerIntent.Tick -> {
                currentState.session?.let { s ->
                    updateState { copy(remainingMs = timerEngine.calculateRemainingMs(s)) }
                }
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
