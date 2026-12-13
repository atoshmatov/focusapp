package uz.toshmatov.focus.core.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import uz.toshmatov.focus.core.design.components.CalmBottomNavBar
import uz.toshmatov.focus.core.design.components.FocusBottomBarHeight
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.feature.analytics.AnalyticsRoute
import uz.toshmatov.focus.feature.blocking.AppBlockingRoute
import uz.toshmatov.focus.feature.dashboard.DashboardRoute
import uz.toshmatov.focus.feature.settings.SettingsRoute
import uz.toshmatov.focus.feature.tasks.TaskListRoute

/**
 * The Home destination of the main graph: its own NavHost with the nested [Screen.HomeGraph] (the five tabs)
 * and the bottom bar. The bar lives only here, so any destination outside Home simply has no bar.
 *
 * @param tabRequest a tab asked for from outside Home (e.g. "back to Dashboard" from the timer, a reminder tap);
 *   selected once and acknowledged with [onTabRequestHandled].
 * @param onOpen opens a destination of the main graph (everything that is not a tab).
 */
@Composable
internal fun HomeScreen(
    tabRequest: String?,
    onTabRequestHandled: () -> Unit,
    onOpen: (String) -> Unit
) {
    val homeNav = rememberNavController()
    val onNavigate: (String) -> Unit = { route ->
        if (NavigationItem.isTab(route)) homeNav.switchTab(route) else onOpen(route)
    }

    LaunchedEffect(tabRequest) {
        if (tabRequest != null) {
            homeNav.switchTab(tabRequest)
            onTabRequestHandled()
        }
    }

    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val currentEntry by homeNav.currentBackStackEntryAsState()
    val selectedRoute = currentEntry?.destination?.route ?: Screen.Dashboard.route

    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = homeNav,
            startDestination = Screen.HomeGraph.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            navigation(startDestination = Screen.Dashboard.route, route = Screen.HomeGraph.route) {
                composable(Screen.Dashboard.route) { DashboardRoute(onNavigate = onNavigate) }
                composable(Screen.TaskList.route) { TaskListRoute(onNavigate = onNavigate) }
                composable(Screen.AppBlocking.route) { AppBlockingRoute() }
                composable(Screen.Analytics.route) {
                    AnalyticsRoute(
                        onOpenMahalla = { onOpen(Screen.Mahalla.route) },
                        onOpenAchievements = { onOpen(Screen.Achievements.route) }
                    )
                }
                composable(Screen.Settings.route) { SettingsRoute(onNavigate = onNavigate) }
            }
        }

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
            currentRoute = selectedRoute,
            onNavigate = homeNav::switchTab,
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

/**
 * Standard bottom-tab switch: keep one tab on top of the start tab, save the stack of the tab being left
 * and restore the one being entered. Back from any tab therefore returns to Dashboard; Back on Dashboard
 * leaves the app.
 */
private fun NavHostController.switchTab(route: String) {
    navigate(route) {
        popUpTo(Screen.Dashboard.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
