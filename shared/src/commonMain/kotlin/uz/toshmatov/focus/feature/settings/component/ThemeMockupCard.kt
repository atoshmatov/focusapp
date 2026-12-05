package uz.toshmatov.focus.feature.settings.component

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.theme.CalmMint
import uz.toshmatov.focus.core.design.theme.ForestInk
import uz.toshmatov.focus.core.design.theme.PureWhite
import uz.toshmatov.focus.core.design.theme.WarmIvory

@Composable
fun ThemeMockupCard(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    isDark: Boolean,
    isSystem: Boolean,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(scheme.surface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) scheme.primary else scheme.outline,
                shape = cardShape
            )
            .softClickable(
                onClick = onClick,
                shape = cardShape,
                pressedScale = 0.94f
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Mini Screen Mockup
            val mockupShape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(mockupShape)
                    .background(
                        when {
                            isSystem -> scheme.surfaceVariant
                            isDark -> ForestInk
                            else -> WarmIvory
                        }
                    )
                    .border(1.dp, scheme.outline.copy(alpha = 0.3f), mockupShape)
                    .padding(6.dp)
            ) {
                // Mini inner card & accent
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CalmMint)
                        )
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (isDark) Color.White.copy(alpha = 0.3f)
                                    else Color.Black.copy(alpha = 0.2f)
                                )
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isDark) Color(0xFF1E3A2F)
                                else PureWhite
                            )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Label & Radio circle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, if (isSelected) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.4f), CircleShape)
                        .background(if (isSelected) scheme.primary else Color.Transparent)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) scheme.primary else scheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
