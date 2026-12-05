package uz.toshmatov.focus.feature.blocking.component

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.BlockingMode

@Composable
fun BlockingModeSelector(
    selectedMode: BlockingMode,
    onSelectMode: (BlockingMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current

    val modes = listOf(
        Triple(BlockingMode.SOFT, strings.softBlock, strings.softBlockDesc),
        Triple(BlockingMode.STRICT, strings.strictBlock, strings.strictBlockDesc),
        Triple(BlockingMode.SCHEDULED, strings.scheduledBlock, strings.scheduledBlockDesc)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = strings.blockingMode.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            ),
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
        )

        modes.forEach { (mode, title, desc) ->
            val isSelected = selectedMode == mode
            FocusCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSelectMode(mode) },
                backgroundColor = if (isSelected) scheme.primaryContainer.copy(alpha = 0.45f) else scheme.surface,
                borderColor = if (isSelected) scheme.primary else scheme.outline,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 6.dp else 1.5.dp,
                                color = if (isSelected) scheme.primary else scheme.outline,
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = scheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}
