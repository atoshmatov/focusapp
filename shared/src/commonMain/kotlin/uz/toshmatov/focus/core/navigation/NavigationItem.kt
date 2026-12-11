package uz.toshmatov.focus.core.navigation

/** The bottom-bar tabs, in bar order. These are the only destinations of [Screen.HomeGraph]. */
enum class NavigationItem(val route: String, val title: String, val iconName: String) {
    DASHBOARD(Screen.Dashboard.route, "Focus", "timer"),
    TASKS(Screen.TaskList.route, "Tasks", "check_circle"),
    BLOCKING(Screen.AppBlocking.route, "Shield", "shield"),
    ANALYTICS(Screen.Analytics.route, "Insights", "bar_chart"),
    SETTINGS(Screen.Settings.route, "Settings", "settings");

    companion object {
        fun isTab(route: String): Boolean = entries.any { it.route == route }
    }
}
