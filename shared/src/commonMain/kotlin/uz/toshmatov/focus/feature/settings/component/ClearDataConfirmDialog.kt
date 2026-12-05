package uz.toshmatov.focus.feature.settings.component

import androidx.compose.runtime.Composable
import uz.toshmatov.focus.core.design.components.FocusDialog
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun ClearDataConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current

    FocusDialog(
        onDismissRequest = onDismiss,
        title = strings.clearData,
        message = strings.clearDataWarning,
        confirmText = strings.clearDataConfirm,
        dismissText = strings.cancel,
        icon = FocusIcons.Trash,
        isDestructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
