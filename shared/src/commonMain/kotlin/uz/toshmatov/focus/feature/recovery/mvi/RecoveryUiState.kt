package uz.toshmatov.focus.feature.recovery.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.FocusSession

data class RecoveryUiState(
    val session: FocusSession? = null,
    val elapsedMinutes: Int = 0,
    val remainingMinutes: Int = 0
) : UiState
