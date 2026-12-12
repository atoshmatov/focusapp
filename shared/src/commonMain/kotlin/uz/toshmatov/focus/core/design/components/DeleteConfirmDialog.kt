package uz.toshmatov.focus.core.design.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.rememberDeleteConfirmStrings

/** Shared "are you sure" dialog for destructive deletes: cancel + red delete button, identical on Android and iOS. */
@Composable
fun DeleteConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = rememberDeleteConfirmStrings()
    FocusDialog(
        onDismissRequest = onDismiss,
        title = title,
        message = message,
        confirmText = strings.delete,
        dismissText = strings.cancel,
        icon = FocusIcons.Trash,
        isDestructive = true,
        destructiveColor = MaterialTheme.colorScheme.error,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
