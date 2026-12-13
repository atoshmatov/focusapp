package uz.toshmatov.focus.feature.analytics.mvi

import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.FocusStats
import uz.toshmatov.focus.domain.model.MonthCalendar

data class AnalyticsUiState(
    val stats: FocusStats = FocusStats(),
    val isLoading: Boolean = false,
    /** 0 = current month, -1 = previous, ... (never positive). */
    val monthOffset: Int = 0,
    val calendar: MonthCalendar = MonthCalendar(),
    /** Day whose detail sheet is open. */
    val selectedDay: LocalDate? = null
) : UiState
