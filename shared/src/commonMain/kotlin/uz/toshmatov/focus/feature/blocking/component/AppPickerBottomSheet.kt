package uz.toshmatov.focus.feature.blocking.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.CalmPrimaryButton
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.FocusSwitch
import uz.toshmatov.focus.core.design.components.FocusTextField
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.BlockableApp

@Composable
fun AppPickerBottomSheet(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    filteredApps: List<BlockableApp>,
    selectedApps: List<BlockableApp>,
    onToggleAppSelection: (BlockableApp) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    FocusBottomSheet(
        onDismiss = onDismiss,
        title = strings.selectAppsTitle
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FocusTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = strings.searchApps,
                leadingIcon = {
                    Icon(
                        imageVector = FocusIcons.Search,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val isSelected = selectedApps.any { it.packageName == app.packageName }
                    val itemShape = RoundedCornerShape(16.dp)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(if (isSelected) scheme.primaryContainer.copy(alpha = 0.5f) else scheme.surface)
                            .border(1.dp, if (isSelected) scheme.primary else scheme.outline.copy(alpha = 0.3f), itemShape)
                            .softClickable(
                                onClick = { onToggleAppSelection(app) },
                                shape = itemShape,
                                pressedScale = 0.96f
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(scheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.appName.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onSecondaryContainer
                                    )
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = scheme.onSurface
                                )
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = scheme.onSurfaceVariant.copy(alpha = 0.65f),
                                        fontSize = 11.sp
                                    )
                                )
                            }

                            FocusSwitch(
                                checked = isSelected,
                                onCheckedChange = { onToggleAppSelection(app) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            CalmPrimaryButton(
                text = "${strings.doneSelection} (${selectedApps.size})",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
