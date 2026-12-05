package uz.toshmatov.focus.feature.recovery

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.core.navigation.Screen
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.recovery.mvi.RecoveryEffect
import uz.toshmatov.focus.feature.recovery.mvi.RecoveryIntent
import uz.toshmatov.focus.feature.recovery.mvi.RecoveryUiState

class RecoveryViewModel(
    private val timerEngine: TimerEngine,
    private val sessionRepository: SessionRepository
) : MviViewModel<RecoveryUiState, RecoveryIntent, RecoveryEffect>(RecoveryUiState()) {

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            sessionRepository.observeActiveSession().collect { session ->
                val elapsed = session?.let { (it.calculateElapsedMs(it.startedAtUtc) / 60_000L).toInt() } ?: 0
                val remaining = session?.let { (it.calculateRemainingMs(it.startedAtUtc) / 60_000L).toInt() } ?: 0
                updateState {
                    copy(
                        session = session,
                        elapsedMinutes = elapsed,
                        remainingMinutes = remaining
                    )
                }
            }
        }
    }

    override fun onIntent(intent: RecoveryIntent) {
        when (intent) {
            is RecoveryIntent.ContinueSession -> {
                viewModelScope.launch {
                    timerEngine.resumeSession()
                    sendEffect(RecoveryEffect.NavigateTo(Screen.ActiveTimer.route))
                }
            }
            is RecoveryIntent.RestartSession -> {
                viewModelScope.launch {
                    val prevTaskTitle = currentState.session?.taskTitleSnapshot
                    val prevTaskId = currentState.session?.taskId
                    val prevPreset = currentState.session?.preset ?: FocusPreset.CLASSIC_POMODORO
                    timerEngine.discardSession()
                    timerEngine.startSession(
                        preset = prevPreset,
                        taskId = prevTaskId,
                        taskTitle = prevTaskTitle
                    )
                    sendEffect(RecoveryEffect.NavigateTo(Screen.ActiveTimer.route))
                }
            }
            is RecoveryIntent.EndSession -> {
                viewModelScope.launch {
                    timerEngine.endSessionEarly()
                    sendEffect(RecoveryEffect.NavigateTo(Screen.Dashboard.route))
                }
            }
        }
    }
}
