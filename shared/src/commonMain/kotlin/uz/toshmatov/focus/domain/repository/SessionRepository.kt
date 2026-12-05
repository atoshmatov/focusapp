package uz.toshmatov.focus.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.FocusSession

interface SessionRepository {
    fun observeActiveSession(): Flow<FocusSession?>
    fun getActiveSession(): FocusSession?
    fun saveSession(session: FocusSession)
    fun observeSessionHistory(): Flow<List<FocusSession>>
    fun getSessionHistory(): List<FocusSession>
    fun deleteSession(id: String)
    fun clearAllSessions()
}
