package uz.toshmatov.focus.feature.blocking.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusSwitch
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.domain.model.BlockableApp

@Composable
fun BlockableAppItemCard(
    app: BlockableApp,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val itemShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(itemShape)
            .background(if (isSelected) scheme.primaryContainer.copy(alpha = 0.35f) else scheme.surface)
            .border(
                width = 1.dp,
                color = if (isSelected) scheme.primary else scheme.outline,
                shape = itemShape
            )
            .softClickable(
                onClick = onToggle,
                shape = itemShape,
                pressedScale = 0.98f
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) scheme.primary else scheme.secondaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.appName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) scheme.onPrimary else scheme.onSecondaryContainer
                    )
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface
                    )
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = scheme.onSurfaceVariant.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }

            FocusSwitch(
                checked = isSelected,
                onCheckedChange = { onToggle() }
            )
        }
    }
}
