package uz.toshmatov.focus.core.design.components

import uz.toshmatov.focus.core.brand.AppBrand
import uz.toshmatov.focus.core.design.theme.FocusTextStyles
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
import androidx.compose.ui.layout.Layout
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
 * Top bar shared by all screens. It owns its horizontal insets, so the parent only adds status-bar
 * and vertical padding (never horizontal padding: that pushed the icons too far from the edge).
 *
 * - Android (Material): title start-aligned right after the back arrow (4dp gap). The arrow glyph and a
 *   bare title both sit on the 20dp content keyline; trailing tonal circle ends on the same keyline.
 * - iOS (26 style): title in the exact geometric centre of the bar, whatever the leading/trailing widths;
 *   back and trailing actions are 44pt Liquid Glass circles on a 16pt margin.
 *
 * - [onBack] != null -> leading [FocusBackButton] (inner screens).
 * - [onNotificationClick] != null -> trailing bell; [hasUnread] adds a small dot.
 * - [action] replaces the trailing bell with a custom slot (use [FocusIconButton] for consistency).
 * Does NOT apply status bar insets: the parent owns them (apply once).
 */
@Composable
fun FocusTopBar(
    modifier: Modifier = Modifier,
    title: String = AppBrand.APP_NAME,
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
                style = FocusIconButtonDefaults.trailingStyle(isIos)
            )
        }
    }
    if (isIos) IosTopBar(modifier, title, onBack, trailing)
    else MaterialTopBar(modifier, title, onBack, trailing)
}

/**
 * Space a screen's scrolling content must reserve below the status bar for the pinned top bar
 * (bar min height 52 + 2*6 padding on iOS = 64). Using less lets the first row slide under the bar's fill.
 */
val FocusTopBarContentOffset = 68.dp

/** Content keyline of every screen (cards, section titles). */
private val ScreenKeyline = 20.dp

/** Material: start-aligned title after the back arrow; insets tuned so glyphs sit on [ScreenKeyline]. */
@Composable
private fun MaterialTopBar(
    modifier: Modifier,
    title: String,
    onBack: (() -> Unit)?,
    trailing: (@Composable () -> Unit)?
) {
    // Back: 48dp target, 24dp glyph centred (12dp) whose arrow is drawn from x=4 -> 16dp of optical inset,
    // i.e. the Material 4dp bar padding lands the arrow tip exactly on the 20dp keyline.
    // Trailing: tonal 40dp circle inside the 48dp target -> 4dp inset.
    val start = if (onBack != null) ScreenKeyline - 16.dp else ScreenKeyline
    val end = if (trailing != null) ScreenKeyline - 4.dp else ScreenKeyline
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(start = start, end = end),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            FocusBackButton(onClick = onBack, isIos = false)
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = title,
            style = FocusTextStyles.ScreenTitle,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/** iOS: 16pt margins, glass circles, title centred on the bar's true centre line. */
@Composable
private fun IosTopBar(
    modifier: Modifier,
    title: String,
    onBack: (() -> Unit)?,
    trailing: (@Composable () -> Unit)?
) {
    val margin = 16.dp
    val titleGap = 8.dp
    Layout(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = margin),
        content = {
            Box { if (onBack != null) FocusBackButton(onClick = onBack, isIos = true) }
            Box { trailing?.invoke() }
            Text(
                text = title,
                style = FocusTextStyles.ScreenTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val lead = measurables[0].measure(loose)
        val trail = measurables[1].measure(loose)
        // Symmetric reserve: the wider side decides, so the title's centre == the bar's centre.
        val side = maxOf(lead.width, trail.width)
        val gap = if (side > 0) titleGap.roundToPx() else 0
        val titleMax = (constraints.maxWidth - 2 * (side + gap)).coerceAtLeast(0)
        val titleP = measurables[2].measure(loose.copy(maxWidth = titleMax))
        val height = maxOf(constraints.minHeight, lead.height, trail.height, titleP.height)
        layout(constraints.maxWidth, height) {
            lead.placeRelative(0, (height - lead.height) / 2)
            trail.placeRelative(constraints.maxWidth - trail.width, (height - trail.height) / 2)
            titleP.placeRelative((constraints.maxWidth - titleP.width) / 2, (height - titleP.height) / 2)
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
