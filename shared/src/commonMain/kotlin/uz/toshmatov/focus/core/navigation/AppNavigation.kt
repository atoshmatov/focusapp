package uz.toshmatov.focus.core.navigation

import androidx.navigation.NavGraph
import androidx.navigation.NavHostController
import uz.toshmatov.focus.isIosPlatform

/**
 * Bottom-tab switch, the standard Navigation pattern (popUpTo + saveState / launchSingleTop / restoreState):
 * the tab being left keeps its state, the tab being entered gets its saved state back.
 *
 * - Android (Material): tabs sit on top of Dashboard, so system Back (and predictive back) from any tab
 *   returns to Dashboard and Back on Dashboard leaves the app.
 * - iOS (HIG): every tab is the root of the stack, so there is nothing to go back to and the edge-swipe-back
 *   gesture does nothing on a tab (iOS tab bars never "go back" between tabs).
 */
internal fun NavHostController.navigateToTab(tab: NavigationItem) {
    navigate(tab.route) {
        if (isIosPlatform) {
            popUpTo(graph.id) { saveState = true }
        } else {
            popUpTo<AppRoute.Dashboard> { saveState = true }
        }
        launchSingleTop = true
        restoreState = true
    }
}

/** Back to the tabs (full-screen pages above them are closed) with [tab] selected. */
internal fun NavHostController.showTab(tab: NavigationItem) {
    val lastTabEntry = currentBackStack.value.lastOrNull { NavigationItem.of(it.destination) != null }
    if (lastTabEntry == null) {
        // Nothing but full-screen pages (the first-run introduction): the tabs start over from Dashboard.
        navigate(AppRoute.Dashboard) { rootDestinationId()?.let { popUpTo(it) { inclusive = true } } }
        if (tab != NavigationItem.DASHBOARD) navigateToTab(tab)
        return
    }
    popBackStack(lastTabEntry.destination.id, inclusive = false)
    if (NavigationItem.of(lastTabEntry.destination) != tab) navigateToTab(tab)
}

/**
 * Single entry point for navigation requests from screens. Tabs go through [showTab]; Welcome replaces the whole
 * stack; any other page sits directly on the current tab, so Back returns to the tab and one flow page replaces
 * another (timer -> session complete) instead of stacking up.
 */
internal fun NavHostController.open(route: AppRoute) {
    val tab = NavigationItem.entries.firstOrNull { it.route == route }
    when {
        tab != null -> showTab(tab)
        route == AppRoute.Welcome -> navigate(route) {
            rootDestinationId()?.let { popUpTo(it) { inclusive = true } }
            launchSingleTop = true
        }
        else -> navigate(route) {
            currentBackStack.value.lastOrNull { NavigationItem.of(it.destination) != null }
                ?.let { popUpTo(it.destination.id) }
            launchSingleTop = true
        }
    }
}

/** The bottom-most screen of the back stack (graphs excluded). */
private fun NavHostController.rootDestinationId(): Int? =
    currentBackStack.value.firstOrNull { it.destination !is NavGraph }?.destination?.id
