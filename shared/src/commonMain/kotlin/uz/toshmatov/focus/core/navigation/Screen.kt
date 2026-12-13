package uz.toshmatov.focus.core.navigation

sealed class Screen(val route: String) {
    /** Root graph: the Home container plus every full-screen destination (no bottom bar there). */
    data object MainGraph : Screen("main_graph")
    /** Destination in [MainGraph] that hosts the bottom bar and the nested [HomeGraph]. */
    data object Home : Screen("home")
    /** Nested graph inside [Home]: exactly the bottom-bar tabs, starting at [Dashboard]. */
    data object HomeGraph : Screen("home_graph")

    /** First-run introduction; replaces the whole main graph content. */
    data object Welcome : Screen("welcome")
    /** Same introduction replayed from Settings; sits on top of Home so Back returns there. */
    data object OnboardingReplay : Screen("onboarding_replay")
    data object Dashboard : Screen("dashboard")
    data object FocusSetup : Screen("focus_setup")
    data object ActiveTimer : Screen("active_timer")
    data object FocusRecovery : Screen("focus_recovery")
    data object SessionComplete : Screen("session_complete")
    data object TaskList : Screen("task_list")
    data object TaskDetail : Screen("task_detail/{taskId}") {
        fun createRoute(taskId: String) = "task_detail/$taskId"
    }
    data object CreateTask : Screen("create_task")
    data object AppBlocking : Screen("app_blocking")
    data object AppSelection : Screen("app_selection")
    data object PermissionSetup : Screen("permission_setup")
    data object Mahalla : Screen("mahalla")
    data object Achievements : Screen("achievements")
    data object Analytics : Screen("analytics")
    data object History : Screen("history")
    data object Settings : Screen("settings")
    data object AppearanceSettings : Screen("appearance_settings")
    data object NotificationSettings : Screen("notification_settings")
    data object NotificationCenter : Screen("notifications")
    data object AboutPrivacy : Screen("about_privacy")
}
