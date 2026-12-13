package uz.toshmatov.focus.feature.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.CalmSecondaryButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusDialog
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.rememberBackupStrings
import uz.toshmatov.focus.feature.settings.mvi.BackupStatus
import uz.toshmatov.focus.feature.settings.mvi.PendingImport
import uz.toshmatov.focus.feature.settings.mvi.SettingsIntent

/** Export everything to one JSON file / restore it (replacing the current data after a confirmation). */
@Composable
fun BackupCard(
    status: BackupStatus,
    busy: Boolean,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = rememberBackupStrings()

    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 18.dp) {
        Column {
            Text(
                text = strings.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.description,
                style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
            )
            Spacer(Modifier.height(16.dp))
            CalmSecondaryButton(
                text = strings.exportAction,
                onClick = { if (!busy) onIntent(SettingsIntent.ExportBackup) },
                icon = FocusIcons.Tasks,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            CalmSecondaryButton(
                text = strings.importAction,
                onClick = { if (!busy) onIntent(SettingsIntent.ImportBackup) },
                icon = FocusIcons.Refresh,
                modifier = Modifier.fillMaxWidth()
            )
            val message = when (status) {
                BackupStatus.None -> null
                BackupStatus.ExportDone -> strings.exportDone
                BackupStatus.ExportFailed -> strings.errorExport
                BackupStatus.ImportDone -> strings.importDone
                is BackupStatus.ImportFailed -> strings.errorText(status.error)
            }
            if (message != null) {
                Spacer(Modifier.height(12.dp))
                val isError = status is BackupStatus.ExportFailed || status is BackupStatus.ImportFailed
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isError) scheme.error else scheme.primary
                )
            }
        }
    }
}

@Composable
fun ImportBackupConfirmDialog(
    pending: PendingImport,
    onIntent: (SettingsIntent) -> Unit
) {
    val strings = rememberBackupStrings()
    FocusDialog(
        onDismissRequest = { onIntent(SettingsIntent.DismissImportBackup) },
        title = strings.confirmTitle,
        message = strings.confirmMessage(pending.tasks, pending.habits, pending.sessions),
        confirmText = strings.confirmAction,
        dismissText = strings.cancel,
        icon = FocusIcons.Trash,
        isDestructive = true,
        onConfirm = { onIntent(SettingsIntent.ConfirmImportBackup) },
        onDismiss = { onIntent(SettingsIntent.DismissImportBackup) }
    )
}
