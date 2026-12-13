package uz.toshmatov.focus.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.CalmBottomNavBar
import uz.toshmatov.focus.core.design.components.FocusBottomBarHeight
import uz.toshmatov.focus.core.localization.LocalStrings

/**
 * The floating pill bar (with the soft veil behind it) of the top-level tabs. Visible only while [currentTab] is a
 * tab; while fading out it keeps showing the last tab.
 */
@Composable
internal fun TabBottomBar(
    currentTab: NavigationItem?,
    onSelect: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var shownTab by remember { mutableStateOf(currentTab ?: NavigationItem.DASHBOARD) }
    if (currentTab != null) shownTab = currentTab

    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    AnimatedVisibility(
        visible = currentTab != null,
        enter = fadeIn(tween(BAR_FADE_MS)),
        exit = fadeOut(tween(BAR_FADE_MS)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(Modifier.fillMaxWidth()) {
            // Gradient veil behind the floating pill bar, so tab content scrolls under it cleanly.
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(navInset + FocusBottomBarHeight + 14.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.45f to scheme.background.copy(alpha = 0.85f),
                            1f to scheme.background.copy(alpha = 0.98f)
                        )
                    )
            )
            CalmBottomNavBar(
                selected = shownTab,
                onSelect = onSelect,
                labels = mapOf(
                    NavigationItem.DASHBOARD to strings.navFocus,
                    NavigationItem.TASKS to strings.navTasks,
                    NavigationItem.BLOCKING to strings.navShield,
                    NavigationItem.ANALYTICS to strings.navStats,
                    NavigationItem.SETTINGS to strings.navSettings
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = navInset, start = 14.dp, end = 14.dp)
                    .fillMaxWidth()
            )
        }
    }
}

private const val BAR_FADE_MS = 200
