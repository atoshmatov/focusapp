package uz.toshmatov.focus.feature.blocking.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.theme.warningColor
import uz.toshmatov.focus.core.localization.IosBlockingStrings
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import uz.toshmatov.focus.platform.SystemAppSelection

/** iOS: Screen Time consent is missing. Explains why and offers to ask (again). */
@Composable
fun IosScreenTimePermissionCard(
    status: BlockingAuthorizationStatus,
    strings: IosBlockingStrings,
    onRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notAsked = status == BlockingAuthorizationStatus.NOT_DETERMINED
    FocusCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = warningColor().copy(alpha = 0.12f),
        borderColor = warningColor().copy(alpha = 0.40f),
        contentPadding = 16.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(warningColor().copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(FocusIcons.Shield, contentDescription = null, tint = warningColor(), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (notAsked) strings.permissionTitle else strings.deniedTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (notAsked) strings.permissionDesc else strings.deniedDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        CalmPrimaryButton(
            text = if (notAsked) strings.permissionButton else strings.retryButton,
            onClick = onRequest,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** iOS: replaces the installed-apps list. Shows only counts — app identities stay inside iOS. */
@Composable
fun IosAppSelectionCard(
    selection: SystemAppSelection,
    strings: IosBlockingStrings,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.pickerTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = scheme.onSurface
            )
            Text(
                text = strings.selectionSummary(selection.apps, selection.categories),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selection.isEmpty) scheme.onSurfaceVariant else scheme.primary
            )
            Text(
                text = strings.pickerDesc,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))
        CalmPrimaryButton(
            text = if (selection.isEmpty) strings.pickerButton else strings.pickerChangeButton,
            onClick = onOpenPicker,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
