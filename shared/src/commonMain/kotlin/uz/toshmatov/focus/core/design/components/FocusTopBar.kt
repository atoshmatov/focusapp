package uz.toshmatov.focus.core.design.components

import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.isIosPlatform
import uz.toshmatov.focus.core.design.theme.FocusTheme
import uz.toshmatov.focus.core.localization.LocalStrings

/**
 * Minimal top bar shared by all screens. Android uses the Material look (start-aligned title);
 * iOS uses a centred, more compact bar with a bare chevron back button ([isIosPlatform]).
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
    action: (@Composable () -> Unit)? = null,
    isIos: Boolean = isIosPlatform
) {
    val trailing: (@Composable () -> Unit)? = action ?: onNotificationClick?.let { click ->
        {
            FocusIconButton(
                icon = FocusIcons.Bell,
                contentDescription = LocalStrings.current.notifications,
                onClick = click,
                badge = hasUnread,
                plain = isIos,
                tint = if (isIos) MaterialTheme.colorScheme.primary else null
            )
        }
    }
    if (isIos) IosTopBar(modifier, title, onBack, trailing)
    else MaterialTopBar(modifier, title, onBack, trailing)
}

/** Material: start-aligned title, tonal back button. */
@Composable
private fun MaterialTopBar(
    modifier: Modifier,
    title: String,
    onBack: (() -> Unit)?,
    trailing: (@Composable () -> Unit)?
) {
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
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.invoke()
    }
}

/** iOS: compact 44dp bar, centred inline title, bare chevron back, no divider or blur. */
@Composable
private fun IosTopBar(
    modifier: Modifier,
    title: String,
    onBack: (() -> Unit)?,
    trailing: (@Composable () -> Unit)?
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        contentAlignment = Alignment.Center
    ) {
        if (onBack != null) {
            FocusIconButton(
                icon = FocusIcons.ChevronLeft,
                contentDescription = LocalStrings.current.navigateBack,
                onClick = onBack,
                plain = true,
                tint = scheme.primary,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
        Text(
            text = title,
            style = FocusTextStyles.ScreenTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
            color = scheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 52.dp)
        )
        if (trailing != null) {
            Box(Modifier.align(Alignment.CenterEnd)) { trailing() }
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

@Preview
@Composable
private fun FocusTopBarIosPreview() {
    FocusTheme {
        FocusTopBar(title = "Bildirishnomalar", onBack = {}, onNotificationClick = {}, isIos = true)
    }
}
