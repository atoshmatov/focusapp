package uz.toshmatov.focus.feature.focus.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.FocusSession

data class ActiveTimerUiState(
    val session: FocusSession? = null,
    val remainingMs: Long = 0L,
    val showDiscardDialog: Boolean = false
) : UiState
