package uz.toshmatov.focus.feature.recovery.mvi

import uz.toshmatov.focus.core.mvi.UiIntent

sealed interface RecoveryIntent : UiIntent {
    data object ContinueSession : RecoveryIntent
    data object RestartSession : RecoveryIntent
    data object EndSession : RecoveryIntent
}
