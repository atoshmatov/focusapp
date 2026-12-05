package uz.toshmatov.focus.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Premium Calm FocusCard.
 * Sleek 14dp rounded corners (moderated from bulky 22dp), crisp high-contrast border,
 * soft tactile elevation, and softClickable spring press interaction when clickable.
 */
@Composable
fun FocusCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    elevation: Dp = 1.dp,
    contentPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val scheme = MaterialTheme.colorScheme

    val cardModifier = if (onClick != null) {
        modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = scheme.primary.copy(alpha = 0.08f),
                spotColor = scheme.primary.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .softClickable(
                onClick = onClick,
                shape = shape,
                pressedScale = 0.98f
            )
    } else {
        modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = scheme.primary.copy(alpha = 0.08f),
                spotColor = scheme.primary.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
    }

    Box(modifier = cardModifier) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}
