package uz.toshmatov.focus.feature.notifications.inbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.compose.koinInject
import uz.toshmatov.focus.core.localization.NotificationUiStrings
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.PlatformClock
import uz.toshmatov.focus.platform.PlatformKeyValueStorage

/** Persists which derived inbox entries were read or dismissed (key-value storage, newline-joined ids). */
class NotificationInboxStore(
    private val storage: PlatformKeyValueStorage,
    private val clock: PlatformClock,
) {

    private val _state = MutableStateFlow(load())
    val state: StateFlow<InboxState> = _state.asStateFlow()

    fun markRead(id: String) = mutate { it.copy(readIds = (it.readIds + id).capped()) }

    fun markAllRead() = mutate { it.copy(readBeforeUtc = clock.currentTimeUtcMillis(), readIds = emptySet()) }

    fun dismiss(id: String) = mutate { it.copy(dismissedIds = (it.dismissedIds + id).capped()) }

    /** In-app "test" entry (system kind); lives until the process ends. */
    fun addTest() = _state.update { it.copy(testAtUtc = it.testAtUtc + clock.currentTimeUtcMillis()) }

    private fun mutate(block: (InboxState) -> InboxState) {
        _state.update(block)
        val s = _state.value
        storage.putString(KEY_READ_BEFORE, s.readBeforeUtc.toString())
        storage.putString(KEY_READ_IDS, s.readIds.joinToString("\n"))
        storage.putString(KEY_DISMISSED_IDS, s.dismissedIds.joinToString("\n"))
    }

    private fun load() = InboxState(
        readBeforeUtc = storage.getString(KEY_READ_BEFORE)?.toLongOrNull() ?: 0L,
        readIds = storage.getString(KEY_READ_IDS).toIdSet(),
        dismissedIds = storage.getString(KEY_DISMISSED_IDS).toIdSet(),
    )

    private fun String?.toIdSet(): Set<String> =
        this?.split("\n")?.filter { it.isNotBlank() }?.toSet().orEmpty()

    /** Ids older than the 7-day window are useless; keep only the newest ones. */
    private fun Set<String>.capped(): Set<String> = if (size <= MAX_IDS) this else toList().takeLast(MAX_IDS).toSet()

    private companion object {
        const val KEY_READ_BEFORE = "inbox_read_before_utc"
        const val KEY_READ_IDS = "inbox_read_ids"
        const val KEY_DISMISSED_IDS = "inbox_dismissed_ids"
        const val MAX_IDS = 400
    }
}

/** Live inbox for the UI: re-derived when data or read state changes, and once a minute for relative times. */
@Composable
fun rememberInboxFeed(
    strings: NotificationUiStrings,
    store: NotificationInboxStore = koinInject(),
    habitRepository: HabitRepository = koinInject(),
    taskRepository: TaskRepository = koinInject(),
    sessionRepository: SessionRepository = koinInject(),
    clock: PlatformClock = koinInject(),
): InboxFeedState {
    val habits by habitRepository.observeHabits().collectAsState(initial = emptyList())
    val completions by habitRepository.observeCompletions().collectAsState(initial = emptyList())
    val tasks by taskRepository.observeTasks().collectAsState(initial = emptyList())
    val sessions by sessionRepository.observeSessionHistory().collectAsState(initial = emptyList())
    val state by store.state.collectAsState()
    var now by remember { mutableLongStateOf(clock.currentTimeUtcMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            now = clock.currentTimeUtcMillis()
        }
    }
    // A state change (mark read, test) is user-driven: refresh "now" so a fresh test entry is not in the future.
    LaunchedEffect(state) { now = clock.currentTimeUtcMillis() }
    val items = remember(habits, completions, tasks, sessions, state, strings, now) {
        NotificationFeed.build(habits, completions, tasks, sessions, state, strings, now)
    }
    return InboxFeedState(items = items, nowUtc = now, store = store)
}

data class InboxFeedState(
    val items: List<InboxNotification>,
    val nowUtc: Long,
    val store: NotificationInboxStore,
) {
    val unreadCount: Int get() = items.count { !it.isRead }
}
