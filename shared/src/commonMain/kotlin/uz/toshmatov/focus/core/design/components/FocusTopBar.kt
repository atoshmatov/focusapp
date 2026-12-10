package uz.toshmatov.focus.core.design.components

import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.theme.FocusTheme
import uz.toshmatov.focus.core.localization.LocalStrings

/**
 * Minimal top bar shared by all screens.
 * - Title: titleLarge SemiBold, single line.
 * - [onBack] != null -> leading [FocusBackButton] (inner screens).
 * - [onNotificationClick] != null -> trailing tonal bell; [hasUnread] adds a small dot.
 * - [action] replaces the trailing bell with a custom slot.
 * Does NOT apply status bar insets: the parent owns them (apply once).
 */
@Composable
fun FocusTopBar(
    modifier: Modifier = Modifier,
    title: String = "FocusFlow",
    onBack: (() -> Unit)? = null,
    onNotificationClick: (() -> Unit)? = null,
    hasUnread: Boolean = false,
    action: (@Composable () -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                FocusBackButton(onClick = onBack)
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = title,
                style = FocusTextStyles.ScreenTitle,
                color = scheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (action != null) {
            action()
        } else if (onNotificationClick != null) {
            FocusIconButton(
                icon = FocusIcons.Bell,
                contentDescription = LocalStrings.current.notifications,
                onClick = onNotificationClick,
                badge = hasUnread
            )
        }
    }
}

@Preview
@Composable
private fun FocusTopBarPreview() {
    FocusTheme {
        FocusTopBar(onNotificationClick = {}, hasUnread = true)
    }
}

@Preview
@Composable
private fun FocusTopBarBackPreview() {
    FocusTheme {
        FocusTopBar(title = "Bildirishnomalar", onBack = {})
    }
}
