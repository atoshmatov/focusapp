package uz.toshmatov.focus.core.design.components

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import uz.toshmatov.focus.core.design.theme.warningColor

/**
 * Universal Custom Dialog for FocusFlow.
 * Modeled for wide screen coverage (usePlatformDefaultWidth = false),
 * balanced concentric corner radius (20dp container, 14dp action buttons),
 * generous comfortable button touch areas without text clipping, and high contrast.
 */
@Composable
fun FocusDialog(
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    confirmText: String = "Tasdiqlash",
    dismissText: String? = "Bekor qilish",
    onConfirm: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    icon: ImageVector? = null,
    isDestructive: Boolean = false,
    destructiveColor: Color = warningColor(),
    properties: DialogProperties = DialogProperties(
        usePlatformDefaultWidth = false,
        dismissOnBackPress = true,
        dismissOnClickOutside = true
    )
) {
    val scheme = MaterialTheme.colorScheme
    val dialogShape = RoundedCornerShape(20.dp)
    val actionShape = RoundedCornerShape(14.dp)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = dialogShape,
                    ambientColor = scheme.primary.copy(alpha = 0.14f),
                    spotColor = scheme.primary.copy(alpha = 0.24f)
                )
                .clip(dialogShape)
                .background(scheme.surface)
                .border(1.dp, scheme.outline, dialogShape)
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (icon != null) {
                    val badgeBg = if (isDestructive) {
                        destructiveColor.copy(alpha = 0.15f)
                    } else {
                        scheme.primaryContainer
                    }
                    val badgeTint = if (isDestructive) {
                        destructiveColor
                    } else {
                        scheme.primary
                    }

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 21.sp,
                        fontSize = 14.sp
                    ),
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                // Action buttons: comfortable, generous horizontal room
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (dismissText != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(actionShape)
                                .background(scheme.secondaryContainer)
                                .border(1.dp, scheme.outline, actionShape)
                                .softClickable(
                                    onClick = {
                                        onDismiss?.invoke() ?: onDismissRequest()
                                    },
                                    shape = actionShape,
                                    pressedScale = 0.95f
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dismissText,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                color = scheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    val confirmBg = if (isDestructive) {
                        destructiveColor
                    } else {
                        scheme.primary
                    }
                    val confirmTextClr = if (isDestructive) {
                        Color.White
                    } else {
                        scheme.onPrimary
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(actionShape)
                            .background(confirmBg)
                            .softClickable(
                                onClick = onConfirm,
                                shape = actionShape,
                                pressedScale = 0.95f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = confirmText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = confirmTextClr,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
