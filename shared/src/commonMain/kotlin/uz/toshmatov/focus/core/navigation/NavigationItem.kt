package uz.toshmatov.focus.core.navigation

enum class NavigationItem(val route: String, val title: String, val iconName: String) {
    DASHBOARD("dashboard", "Focus", "timer"),
    TASKS("task_list", "Tasks", "check_circle"),
    BLOCKING("app_blocking", "Shield", "shield"),
    ANALYTICS("analytics", "Insights", "bar_chart"),
    SETTINGS("settings", "Settings", "settings")
}
