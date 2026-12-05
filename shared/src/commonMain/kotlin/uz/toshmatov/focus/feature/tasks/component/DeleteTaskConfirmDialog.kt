package uz.toshmatov.focus.feature.tasks.component

import androidx.compose.runtime.Composable
import uz.toshmatov.focus.core.design.components.FocusDialog
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun DeleteTaskConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current

    FocusDialog(
        onDismissRequest = onDismiss,
        title = strings.deleteTask,
        message = strings.taskDeleteConfirm,
        confirmText = strings.deleteTask,
        dismissText = strings.cancel,
        icon = FocusIcons.Trash,
        isDestructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
