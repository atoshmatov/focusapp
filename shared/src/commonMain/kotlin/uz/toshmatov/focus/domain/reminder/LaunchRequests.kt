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
}
