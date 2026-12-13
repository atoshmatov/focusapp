package uz.toshmatov.focus.feature.focus.mvi

import uz.toshmatov.focus.core.mvi.UiIntent

sealed interface ActiveTimerIntent : UiIntent {
    data object Tick : ActiveTimerIntent
    data object PauseSession : ActiveTimerIntent
    data object ResumeSession : ActiveTimerIntent
    data object FinishSessionEarly : ActiveTimerIntent
    data object RequestDiscard : ActiveTimerIntent
    data object ConfirmDiscard : ActiveTimerIntent
    data object DismissDiscardDialog : ActiveTimerIntent
    data object MinimizeTimer : ActiveTimerIntent
    /** Mutes / unmutes the focus sound for this session only. */
    data object ToggleFocusSoundMute : ActiveTimerIntent
}
