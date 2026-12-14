package uz.toshmatov.focus.feature.blocking.mvi

import uz.toshmatov.focus.core.mvi.UiIntent
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingMode

sealed interface AppBlockingIntent : UiIntent {
    data class ToggleProtection(val enabled: Boolean) : AppBlockingIntent
    data class SelectMode(val mode: BlockingMode) : AppBlockingIntent
    data class ToggleAppSelection(val app: BlockableApp) : AppBlockingIntent
    data object OpenAppPicker : AppBlockingIntent
    data object CloseAppPicker : AppBlockingIntent
    data class UpdateSearchQuery(val query: String) : AppBlockingIntent
    data object RequestSystemPermission : AppBlockingIntent
    data object OpenSystemPicker : AppBlockingIntent
    data object ConfirmUsageDisclosure : AppBlockingIntent
    data object DismissUsageDisclosure : AppBlockingIntent
}
