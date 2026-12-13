package uz.toshmatov.focus.domain.sound

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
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
    val uzbekNewAlphabet: Boolean
)

/** Pure policy: the sound plays only while a focus phase is RUNNING; pause, breaks, finish and no session are silent. */
fun desiredFocusSound(session: FocusSession?, prefs: UserPreferences): DesiredFocusSound {
    val sound = FocusSound.fromId(prefs.focusSound)
    val active = session != null &&
        session.status == SessionStatus.RUNNING &&
        session.phase == SessionPhase.FOCUS
    return DesiredFocusSound(
        sound = if (active) sound else FocusSound.OFF,
        volume = prefs.focusSoundVolume.coerceIn(0f, 1f),
        untilUtc = if (active) session?.expectedEndAtUtc?.takeIf { it > 0L } else null,
        languageCode = prefs.languageCode,
        uzbekNewAlphabet = prefs.uzbekNewAlphabet
    )
}

/**
 * Keeps the platform [FocusSoundPlayer] in step with the active session and the user's sound settings. Lives for the
 * whole process (a Koin singleton), so the sound keeps going while the app is in the background.
 */
class FocusSoundController(
    private val sessionRepository: SessionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val player: FocusSoundPlayer,
    private val clock: PlatformClock,
    private val scope: CoroutineScope,
    private val loadAudio: suspend (FocusSound) -> ByteArray?
) {
    private var playing: FocusSound = FocusSound.OFF
    private var started = false

    fun start() {
        if (started) return
        started = true
        scope.launch {
            combine(
                sessionRepository.observeActiveSession(),
                preferencesRepository.observePreferences()
            ) { session, prefs -> desiredFocusSound(session, prefs) }
                .distinctUntilChanged()
                .collectLatest(::apply)
        }
    }

    private suspend fun apply(desired: DesiredFocusSound) {
        if (desired.sound == FocusSound.OFF) {
            stopPlayback()
            return
        }
        if (playing == desired.sound) {
            player.setVolume(desired.volume)
        } else {
            val audio = runCatching { loadAudio(desired.sound) }.getOrNull()
            if (audio == null) {
                stopPlayback()
                return
            }
            val language = AppLanguage.entries.firstOrNull { it.code == desired.languageCode } ?: AppLanguage.UZ
            val strings = getFocusSoundStrings(language, desired.uzbekNewAlphabet)
            player.play(
                key = desired.sound.id,
                audio = audio,
                volume = desired.volume,
                notice = FocusSoundNotice(strings.notificationTitle, strings.notificationText(strings.nameOf(desired.sound)))
            )
            playing = desired.sound
        }
        // Safety net: if nobody completes the session at its end, still go quiet. Cancelled by the next emission.
        desired.untilUtc?.let { end ->
            delay((end - clock.currentTimeUtcMillis()).coerceAtLeast(0L))
            stopPlayback()
        }
    }

    private fun stopPlayback() {
        if (playing != FocusSound.OFF) {
            player.stop()
            playing = FocusSound.OFF
        }
    }

    private var previewJob: Job? = null

    /** Settings preview: plays [sound] for a few seconds, unless a running session already makes it audible. */
    fun preview(sound: FocusSound, volume: Float) {
        previewJob?.cancel()
        previewJob = scope.launch {
            if (sessionSoundActive()) return@launch
            if (sound == FocusSound.OFF) {
                stopPlayback()
                return@launch
            }
            val audio = runCatching { loadAudio(sound) }.getOrNull() ?: return@launch
            player.play(sound.id, audio, volume.coerceIn(0f, 1f), FocusSoundNotice("", ""))
            playing = sound
            delay(PREVIEW_MS)
            if (!sessionSoundActive()) stopPlayback()
        }
    }

    private suspend fun sessionSoundActive(): Boolean =
        desiredFocusSound(sessionRepository.getActiveSession(), preferencesRepository.getPreferences()).sound != FocusSound.OFF

    private companion object {
        const val PREVIEW_MS = 4_000L
    }
}
