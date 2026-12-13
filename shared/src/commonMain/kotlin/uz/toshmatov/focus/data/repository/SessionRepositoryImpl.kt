package uz.toshmatov.focus.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.platform.PlatformKeyValueStorage
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage

class SessionRepositoryImpl(
    private val storage: PlatformKeyValueStorage = createPlatformKeyValueStorage()
) : SessionRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val sessionsState = MutableStateFlow<List<FocusSession>>(loadInitialSessions())
    private val activeSessionState = MutableStateFlow<FocusSession?>(loadInitialActiveSession())

    private fun loadInitialSessions(): List<FocusSession> {
        return try {
            val saved = storage.getString(KEY_SESSIONS)
            if (!saved.isNullOrBlank()) {
                json.decodeFromString<List<FocusSession>>(saved)
            } else {
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun loadInitialActiveSession(): FocusSession? {
        return try {
            val saved = storage.getString(KEY_ACTIVE_SESSION)
            if (!saved.isNullOrBlank()) {
                json.decodeFromString<FocusSession>(saved)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun persist(sessions: List<FocusSession>, active: FocusSession?) {
        sessionsState.value = sessions
        activeSessionState.value = active
        try {
            storage.putString(KEY_SESSIONS, json.encodeToString(sessions))
            if (active != null) {
                storage.putString(KEY_ACTIVE_SESSION, json.encodeToString(active))
            } else {
                storage.remove(KEY_ACTIVE_SESSION)
            }
        } catch (_: Exception) {}
    }

    override fun observeActiveSession(): Flow<FocusSession?> = activeSessionState.asStateFlow()

    override fun getActiveSession(): FocusSession? = activeSessionState.value

    override fun saveSession(session: FocusSession) {
        val newActive = if (session.status == SessionStatus.RUNNING || session.status == SessionStatus.PAUSED || session.status == SessionStatus.READY) {
            session
        } else {
            if (activeSessionState.value?.id == session.id) null else activeSessionState.value
        }

        val currentList = sessionsState.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == session.id }
        if (index >= 0) {
            currentList[index] = session
        } else {
            currentList.add(0, session)
        }

        persist(currentList, newActive)
    }

    override fun observeSessionHistory(): Flow<List<FocusSession>> {
        return sessionsState.asStateFlow().map { list ->
            list.filter { it.status == SessionStatus.COMPLETED || it.status == SessionStatus.ENDED_EARLY }
        }
    }

    override fun getSessionHistory(): List<FocusSession> {
        return sessionsState.value.filter {
            it.status == SessionStatus.COMPLETED || it.status == SessionStatus.ENDED_EARLY
        }
    }

    override fun deleteSession(id: String) {
        val updated = sessionsState.value.filterNot { it.id == id }
        val newActive = if (activeSessionState.value?.id == id) null else activeSessionState.value
        persist(updated, newActive)
    }

    override fun clearAllSessions() {
        storage.remove(KEY_SESSIONS)
        storage.remove(KEY_ACTIVE_SESSION)
        sessionsState.value = emptyList()
        activeSessionState.value = null
    }

    override fun replaceHistory(sessions: List<FocusSession>) {
        val active = activeSessionState.value
        val finished = sessions.filter { it.status == SessionStatus.COMPLETED || it.status == SessionStatus.ENDED_EARLY }
        val merged = if (active != null) listOf(active) + finished.filterNot { it.id == active.id } else finished
        persist(merged, active)
    }

    companion object {
        private const val KEY_SESSIONS = "pref_sessions_history_v1"
        private const val KEY_ACTIVE_SESSION = "pref_active_session_v1"
    }
}
