package uz.toshmatov.focus

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.FocusSound
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.sound.FocusSoundController
import uz.toshmatov.focus.domain.sound.desiredFocusSound
import uz.toshmatov.focus.platform.FocusSoundNotice
import uz.toshmatov.focus.platform.FocusSoundPlayer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FocusSoundTest {

    private fun session(
        status: SessionStatus = SessionStatus.RUNNING,
        phase: SessionPhase = SessionPhase.FOCUS,
        endAt: Long = 1_000_000L
    ) = FocusSession(id = "s", preset = FocusPreset.CLASSIC_POMODORO, status = status, phase = phase, expectedEndAtUtc = endAt)

    private val rainPrefs = UserPreferences(focusSound = "rain", focusSoundVolume = 0.5f)

    @Test
    fun playsOnlyWhileFocusPhaseIsRunning() {
        assertEquals(FocusSound.RAIN, desiredFocusSound(session(), rainPrefs).sound)
        assertEquals(FocusSound.OFF, desiredFocusSound(session(status = SessionStatus.PAUSED), rainPrefs).sound)
        assertEquals(FocusSound.OFF, desiredFocusSound(session(status = SessionStatus.COMPLETED), rainPrefs).sound)
        assertEquals(FocusSound.OFF, desiredFocusSound(session(phase = SessionPhase.SHORT_BREAK), rainPrefs).sound)
        assertEquals(FocusSound.OFF, desiredFocusSound(null, rainPrefs).sound)
        assertEquals(FocusSound.OFF, desiredFocusSound(session(), UserPreferences()).sound)
    }

    @Test
    fun unknownSoundIdFallsBackToOffAndVolumeIsClamped() {
        val d = desiredFocusSound(session(), UserPreferences(focusSound = "nope", focusSoundVolume = 3f))
        assertEquals(FocusSound.OFF, d.sound)
        assertEquals(1f, d.volume)
    }

    private class FakePlayer : FocusSoundPlayer {
        val events = mutableListOf<String>()
        /** Whether each play() carried the session notice (Android foreground service) or was a silent preview. */
        val foreground = mutableListOf<Boolean>()
        override fun play(key: String, audio: ByteArray, volume: Float, notice: FocusSoundNotice) {
            events += "play:$key:$volume"
            foreground += notice.title.isNotEmpty()
        }
        override fun setVolume(volume: Float) { events += "vol:$volume" }
        override fun stop() { events += "stop" }
    }

    private class FakeSessions(initial: FocusSession?) : SessionRepository {
        val active = MutableStateFlow(initial)
        override fun observeActiveSession(): Flow<FocusSession?> = active
        override fun getActiveSession() = active.value
        override fun saveSession(session: FocusSession) { active.value = session }
        override fun observeSessionHistory(): Flow<List<FocusSession>> = MutableStateFlow(emptyList())
        override fun getSessionHistory() = emptyList<FocusSession>()
        override fun deleteSession(id: String) {}
        override fun clearAllSessions() {}
        override fun replaceHistory(sessions: List<FocusSession>) {}
    }

    private class FakePrefs(initial: UserPreferences) : PreferencesRepository {
        val state = MutableStateFlow(initial)
        override fun observePreferences(): Flow<UserPreferences> = state
        override suspend fun getPreferences() = state.value
        override suspend fun updatePreferences(prefs: UserPreferences) { state.value = prefs }
        override suspend fun setDefaultPreset(preset: FocusPreset) {}
        override suspend fun setOnboardingCompleted(completed: Boolean) {}
        override suspend fun clearPreferences() {}
    }

    @Test
    fun controllerStartsStopsAndAdjustsVolumeWithoutRestarting() = runTest {
        val clock = FakePlatformClock(currentUtc = 0L)
        val sessions = FakeSessions(null)
        val prefs = FakePrefs(rainPrefs)
        val player = FakePlayer()
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        FocusSoundController(sessions, prefs, player, clock, scope) { byteArrayOf(1, 2, 3) }.start()
        runCurrent()
        assertTrue(player.events.isEmpty())

        sessions.active.value = session()
        runCurrent()
        assertEquals(listOf("play:rain:0.5"), player.events)

        prefs.state.value = rainPrefs.copy(focusSoundVolume = 0.2f)
        runCurrent()
        assertEquals("vol:0.2", player.events.last())
        assertEquals(1, player.events.count { it.startsWith("play") })

        sessions.active.value = session(status = SessionStatus.PAUSED)
        runCurrent()
        assertEquals("stop", player.events.last())

        sessions.active.value = session()
        runCurrent()
        assertTrue(player.events.last().startsWith("play:rain"))

        sessions.active.value = null
        runCurrent()
        assertEquals("stop", player.events.last())
    }

    @Test
    fun controllerSilencesAtSessionEndEvenIfNobodyCompletesIt() = runTest {
        val clock = FakePlatformClock(currentUtc = 0L)
        val sessions = FakeSessions(session(endAt = 5_000L))
        val player = FakePlayer()
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        FocusSoundController(sessions, FakePrefs(rainPrefs), player, clock, scope) { byteArrayOf(1) }.start()
        runCurrent()
        assertEquals(1, player.events.size)
        advanceTimeBy(5_001L)
        runCurrent()
        assertEquals("stop", player.events.last())
    }

    @Test
    fun expiredSessionIsSilentAndMutedSessionIsSilent() {
        assertEquals(FocusSound.OFF, desiredFocusSound(session(endAt = 5_000L), rainPrefs, nowUtc = 6_000L).sound)
        assertEquals(FocusSound.RAIN, desiredFocusSound(session(endAt = 5_000L), rainPrefs, nowUtc = 4_000L).sound)
        assertEquals(FocusSound.OFF, desiredFocusSound(session(), rainPrefs, muted = true).sound)
    }

    @Test
    fun settingsChangeAfterSessionEndDoesNotBringTheSoundBack() = runTest {
        val clock = FakePlatformClock(currentUtc = 0L)
        val prefs = FakePrefs(rainPrefs)
        val player = FakePlayer()
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        FocusSoundController(FakeSessions(session(endAt = 5_000L)), prefs, player, clock, scope) { byteArrayOf(1) }.start()
        runCurrent()
        advanceTimeBy(5_001L)
        runCurrent()
        assertEquals("stop", player.events.last())

        // Nobody completed the session (still RUNNING in storage); a volume change must not restart the sound.
        clock.currentUtc = 6_000L
        prefs.state.value = rainPrefs.copy(focusSoundVolume = 0.3f)
        runCurrent()
        assertEquals(1, player.events.count { it.startsWith("play") })
    }

    @Test
    fun previewPlaysBrieflyWithoutServiceAndNeverOutlivesItsTime() = runTest {
        val clock = FakePlatformClock(currentUtc = 0L)
        val sessions = FakeSessions(null)
        val player = FakePlayer()
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        val controller = FocusSoundController(sessions, FakePrefs(rainPrefs), player, clock, scope) { byteArrayOf(1) }
        controller.start()
        runCurrent()

        controller.preview(FocusSound.FOREST)
        runCurrent()
        assertEquals("play:forest:0.5", player.events.last())
        assertEquals(false, player.foreground.last())

        advanceTimeBy(4_001L)
        runCurrent()
        assertEquals("stop", player.events.last())
    }

    @Test
    fun previewTurningIntoSessionRestartsWithTheForegroundNotice() = runTest {
        val clock = FakePlatformClock(currentUtc = 0L)
        val sessions = FakeSessions(null)
        val player = FakePlayer()
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        val controller = FocusSoundController(sessions, FakePrefs(rainPrefs), player, clock, scope) { byteArrayOf(1) }
        controller.start()
        controller.preview(FocusSound.RAIN)
        runCurrent()
        sessions.active.value = session()
        runCurrent()
        assertEquals(2, player.events.count { it.startsWith("play") })
        assertEquals(true, player.foreground.last())

        // The preview timer running out must not silence the session.
        advanceTimeBy(4_001L)
        runCurrent()
        assertTrue(player.events.last().startsWith("play"))
    }

    @Test
    fun previewIsNotHeardOverARunningSession() = runTest {
        val clock = FakePlatformClock(currentUtc = 0L)
        val player = FakePlayer()
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        val controller = FocusSoundController(FakeSessions(session()), FakePrefs(rainPrefs), player, clock, scope) { byteArrayOf(1) }
        controller.start()
        runCurrent()
        controller.preview(FocusSound.WAVES)
        runCurrent()
        assertEquals(listOf("play:rain:0.5"), player.events)
    }

    @Test
    fun muteSilencesOnlyTheCurrentSession() = runTest {
        val clock = FakePlatformClock(currentUtc = 0L)
        val sessions = FakeSessions(session())
        val player = FakePlayer()
        val scope = CoroutineScope(StandardTestDispatcher(testScheduler))
        val controller = FocusSoundController(sessions, FakePrefs(rainPrefs), player, clock, scope) { byteArrayOf(1) }
        controller.start()
        runCurrent()

        controller.toggleSessionMute()
        runCurrent()
        assertEquals("stop", player.events.last())
        assertTrue(controller.sessionMuted.value)

        controller.toggleSessionMute()
        runCurrent()
        assertEquals("play:rain:0.5", player.events.last())

        controller.toggleSessionMute()
        runCurrent()
        sessions.active.value = session().copy(id = "next")
        runCurrent()
        assertEquals("play:rain:0.5", player.events.last())
        assertEquals(false, controller.sessionMuted.value)
    }
}
