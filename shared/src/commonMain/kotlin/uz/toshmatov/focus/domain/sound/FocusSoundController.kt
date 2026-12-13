package uz.toshmatov.focus.domain.sound

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getFocusSoundStrings
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.FocusSound
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.platform.FocusSoundNotice
import uz.toshmatov.focus.platform.FocusSoundPlayer
import uz.toshmatov.focus.platform.PlatformClock

/** What should be audible right now. [sound] is [FocusSound.OFF] when nothing should play. */
data class DesiredFocusSound(
    val sound: FocusSound,
    val volume: Float,
    /** UTC instant the running session ends (the sound is cut then even if nobody completes the session). */
    val untilUtc: Long?,
    val languageCode: String,
    val uzbekNewAlphabet: Boolean,
    /** A few seconds of a sound picked in Settings: no session, so no "now playing" notification / service. */
    val isPreview: Boolean = false
)

/**
 * Pure policy: the sound plays only while a FOCUS phase is RUNNING and not yet past its end, and the user has not
 * muted this session. Pause, breaks, finish, an expired session and no session are silent.
 *
 * @param nowUtc when given, a RUNNING session whose end has passed (nobody completed it yet, e.g. the app was
 *   killed) counts as over: without this a later settings change brought the sound back after the session.
 */
fun desiredFocusSound(
    session: FocusSession?,
    prefs: UserPreferences,
    nowUtc: Long? = null,
    muted: Boolean = false
): DesiredFocusSound {
    val sound = FocusSound.fromId(prefs.focusSound)
    val end = session?.expectedEndAtUtc?.takeIf { it > 0L }
    val active = session != null &&
        session.status == SessionStatus.RUNNING &&
        session.phase == SessionPhase.FOCUS &&
        (nowUtc == null || end == null || nowUtc < end) &&
        !muted
    return DesiredFocusSound(
        sound = if (active) sound else FocusSound.OFF,
        volume = prefs.focusSoundVolume.coerceIn(0f, 1f),
        untilUtc = if (active) end else null,
        languageCode = prefs.languageCode,
        uzbekNewAlphabet = prefs.uzbekNewAlphabet
    )
}

/**
 * Keeps the platform [FocusSoundPlayer] in step with the active session and the user's sound settings. Lives for the
 * whole process (a Koin singleton), so the sound keeps going while the app is in the background.
 *
 * Everything that can make a sound (the session, the Settings preview, the per-session mute) is folded into ONE
 * [DesiredFocusSound] stream with a single collector, so nothing else ever touches the player: the preview can no
 * longer leave a clip playing, cut off the session sound or hide it from the foreground service.
 */
class FocusSoundController(
    private val sessionRepository: SessionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val player: FocusSoundPlayer,
    private val clock: PlatformClock,
    private val scope: CoroutineScope,
    private val loadAudio: suspend (FocusSound) -> ByteArray?
) {
    /** What the player is doing now; OFF when silent. */
    private var playing: DesiredFocusSound? = null
    private var started = false

    /** Sound being previewed from Settings, played at the saved volume (so the slider is heard live). */
    private val preview = MutableStateFlow<FocusSound?>(null)
    private var previewJob: Job? = null

    /** Id of the session the user muted from the timer screen; a new session starts audible again. */
    private val mutedSessionId = MutableStateFlow<String?>(null)

    /** True while the current session is muted (for the timer screen's toggle). */
    val sessionMuted: StateFlow<Boolean> get() = _sessionMuted.asStateFlow()
    private val _sessionMuted = MutableStateFlow(false)

    fun start() {
        if (started) return
        started = true
        scope.launch {
            combine(
                sessionRepository.observeActiveSession(),
                preferencesRepository.observePreferences(),
                mutedSessionId,
                preview
            ) { session, prefs, mutedId, preview ->
                val muted = session != null && session.id == mutedId
                _sessionMuted.value = muted
                val forSession = desiredFocusSound(session, prefs, clock.currentTimeUtcMillis(), muted)
                when {
                    forSession.sound != FocusSound.OFF -> forSession
                    // No audible session (and not a muted one): Settings may preview a clip.
                    preview != null && !muted -> forSession.copy(sound = preview, isPreview = true)
                    else -> forSession
                }
            }
                .distinctUntilChanged()
                .collectLatest(::apply)
        }
    }

    private suspend fun apply(desired: DesiredFocusSound) {
        if (desired.sound == FocusSound.OFF) {
            stopPlayback()
            return
        }
        val current = playing
        if (current != null && current.sound == desired.sound && current.isPreview == desired.isPreview) {
            player.setVolume(desired.volume)
        } else {
            // A preview turning into the session sound restarts the clip, so Android gets its foreground service.
            val audio = runCatching { loadAudio(desired.sound) }.getOrNull()
            if (audio == null) {
                stopPlayback()
                return
            }
            player.play(
                key = desired.sound.id,
                audio = audio,
                volume = desired.volume,
                notice = if (desired.isPreview) FocusSoundNotice("", "") else sessionNotice(desired)
            )
        }
        playing = desired
        // Safety net: if nobody completes the session at its end, still go quiet. Cancelled by the next emission.
        desired.untilUtc?.let { end ->
            delay((end - clock.currentTimeUtcMillis()).coerceAtLeast(0L))
            stopPlayback()
        }
    }

    private fun sessionNotice(desired: DesiredFocusSound): FocusSoundNotice {
        val language = AppLanguage.entries.firstOrNull { it.code == desired.languageCode } ?: AppLanguage.UZ
        val strings = getFocusSoundStrings(language, desired.uzbekNewAlphabet)
        return FocusSoundNotice(strings.notificationTitle, strings.notificationText(strings.nameOf(desired.sound)))
    }

    private fun stopPlayback() {
        if (playing != null) {
            player.stop()
            playing = null
        }
    }

    /**
     * Settings preview: [sound] for a few seconds, then silence. Never touches a running session: while the session
     * makes the sound audible the preview is simply not heard (the session already plays the newly picked sound).
     */
    fun preview(sound: FocusSound) {
        previewJob?.cancel()
        if (sound == FocusSound.OFF) {
            preview.value = null
            return
        }
        preview.value = sound
        previewJob = scope.launch {
            delay(PREVIEW_MS)
            preview.value = null
        }
    }

    /** Mutes / unmutes the sound of the current session only; not saved, and the next session is audible again. */
    fun toggleSessionMute() {
        val session = sessionRepository.getActiveSession() ?: return
        mutedSessionId.value = if (mutedSessionId.value == session.id) null else session.id
    }

    private companion object {
        const val PREVIEW_MS = 4_000L
    }
}
