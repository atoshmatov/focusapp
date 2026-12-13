package uz.toshmatov.focus.domain.reminder

import kotlinx.coroutines.flow.MutableStateFlow

/** Hand-off from a tapped notification (platform) to the UI: which task to open on the focus screen. */
object LaunchRequests {
    /** Task to select on the dashboard; the dashboard clears it once picked up. */
    val pendingTaskId = MutableStateFlow<String?>(null)

    /**
     * Counts reminder taps. Navigation watches this instead of [pendingTaskId], which the dashboard may clear
     * before the UI has seen it.
     */
    val openRequests = MutableStateFlow(0L)

    fun openTask(taskId: String) {
        pendingTaskId.value = taskId
        openRequests.value += 1
    }

    /** A habit reminder was tapped: habits live on the dashboard too, so only the open request is needed. */
    @Suppress("UNUSED_PARAMETER")
    fun openHabit(habitId: String) {
        openRequests.value += 1
    }

    /** Screen asked for by a home-screen widget tap ([WIDGET_MAHALLA], [WIDGET_ACHIEVEMENTS]); the nav host clears it. */
    val pendingScreen = MutableStateFlow<String?>(null)

    /** The focus widget's start button: the dashboard starts a session with its current preset, then clears it. */
    val pendingStartFocus = MutableStateFlow(false)

    /** Entry point for widget taps (Android intent extra / iOS widget URL host). */
    fun openFromWidget(target: String?) {
        when (target) {
            WIDGET_FOCUS -> { pendingStartFocus.value = true; openRequests.value += 1 }
            WIDGET_MAHALLA, WIDGET_ACHIEVEMENTS -> pendingScreen.value = target
            null, "" -> Unit
            else -> openRequests.value += 1
        }
    }

    const val WIDGET_FOCUS = "focus"
    const val WIDGET_MAHALLA = "mahalla"
    const val WIDGET_ACHIEVEMENTS = "achievements"
}
