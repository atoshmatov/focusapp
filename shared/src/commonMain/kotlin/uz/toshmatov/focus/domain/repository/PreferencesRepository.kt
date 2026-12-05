package uz.toshmatov.focus.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.UserPreferences

interface PreferencesRepository {
    fun observePreferences(): Flow<UserPreferences>
    suspend fun getPreferences(): UserPreferences
    suspend fun updatePreferences(prefs: UserPreferences)
    suspend fun setDefaultPreset(preset: FocusPreset)
    suspend fun setOnboardingCompleted(completed: Boolean = true)
    suspend fun clearPreferences()
}
