package uz.toshmatov.focus.core.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings

/**
 * Space a tab screen with [FloatingTopActions] keeps free above its first row (button + top margin + gap),
 * on top of the status-bar inset, so the actions never cover content at rest.
 */
val FloatingTopActionsHeight = FocusIconButtonDefaults.GlassSize + 14.dp

/** Space a tab screen without floating actions keeps below the status bar. */
val TabContentTopGap = 12.dp

/**
 * Actions of a top-level tab, floating in the top-end corner just below the status bar (or the Dynamic
 * Island / notch on iOS) instead of a title bar: soft translucent glass circles, so the content can run
 * edge to edge underneath. Place it last in the screen's root Box, aligned [Alignment.TopEnd].
 */
@Composable
fun FloatingTopActions(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 6.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/** The bell of the notification inbox as a floating glass circle; [hasUnread] adds the dot. */
@Composable
fun FloatingNotificationButton(
    onClick: () -> Unit,
    hasUnread: Boolean,
    modifier: Modifier = Modifier
) {
    FocusIconButton(
        icon = FocusIcons.Bell,
        contentDescription = LocalStrings.current.notifications,
        onClick = onClick,
        badge = hasUnread,
        style = FocusIconButtonStyle.Glass,
        modifier = modifier
    )
}
