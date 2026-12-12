package uz.toshmatov.focus.feature.dashboard.component

import androidx.compose.runtime.Composable
import uz.toshmatov.focus.core.design.components.DeleteConfirmDialog
import uz.toshmatov.focus.core.localization.rememberDeleteConfirmStrings

@Composable
fun DeleteHabitConfirmDialog(
    habitTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = rememberDeleteConfirmStrings()
    DeleteConfirmDialog(
        title = strings.habitTitle,
        message = strings.habitMessage(habitTitle),
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
