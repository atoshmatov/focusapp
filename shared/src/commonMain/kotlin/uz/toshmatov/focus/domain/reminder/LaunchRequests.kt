package uz.toshmatov.focus.domain.reminder

import kotlinx.coroutines.flow.MutableStateFlow

/** Hand-off from a tapped notification (platform) to the UI: which task to open on the focus screen. */
object LaunchRequests {
    val pendingTaskId = MutableStateFlow<String?>(null)
}
