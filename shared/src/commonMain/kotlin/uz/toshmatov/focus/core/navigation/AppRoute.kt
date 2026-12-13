package uz.toshmatov.focus.core.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe destinations of the single app NavHost (`composable<AppRoute.X>`). The five tabs are listed in
 * [NavigationItem]; every other destination is a full-screen page pushed on top of the tabs.
 */
@Serializable
sealed interface AppRoute {
    // Bottom-bar tabs.
    @Serializable data object Dashboard : AppRoute
    @Serializable data object TaskList : AppRoute
    @Serializable data object AppBlocking : AppRoute
    @Serializable data object Analytics : AppRoute
    @Serializable data object Settings : AppRoute

    /** First-run introduction; replaces the whole back stack. */
    @Serializable data object Welcome : AppRoute
    @Serializable data object ActiveTimer : AppRoute
    @Serializable data object FocusRecovery : AppRoute
    @Serializable data object SessionComplete : AppRoute
    @Serializable data object Mahalla : AppRoute
    @Serializable data object Achievements : AppRoute
    @Serializable data object NotificationCenter : AppRoute
}
