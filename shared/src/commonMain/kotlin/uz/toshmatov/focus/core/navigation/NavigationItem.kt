package uz.toshmatov.focus.core.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute

/** The bottom-bar tabs, in bar order. */
enum class NavigationItem(val route: AppRoute) {
    DASHBOARD(AppRoute.Dashboard),
    TASKS(AppRoute.TaskList),
    BLOCKING(AppRoute.AppBlocking),
    ANALYTICS(AppRoute.Analytics),
    SETTINGS(AppRoute.Settings);

    companion object {
        fun isTab(route: AppRoute): Boolean = entries.any { it.route == route }

        /** The tab [destination] shows, or null for a full-screen destination. */
        fun of(destination: NavDestination?): NavigationItem? =
            destination?.let { d -> entries.firstOrNull { d.hasRoute(it.route::class) } }
    }
}
