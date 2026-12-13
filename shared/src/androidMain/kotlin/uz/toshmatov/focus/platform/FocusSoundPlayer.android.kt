package uz.toshmatov.focus.platform

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import java.io.File

/**
 * Loops the clip with [MediaPlayer] (no audio-focus request, so it mixes with other apps). While it plays with a
 * session, [FocusSoundService] runs as a media-playback foreground service so Android keeps the process alive when
 * the app goes to the background.
 */
class AndroidFocusSoundPlayer : FocusSoundPlayer {
    private var player: MediaPlayer? = null
    private var volume: Float = 1f
    private var serviceRunning = false

    override fun play(key: String, audio: ByteArray, volume: Float, notice: FocusSoundNotice) {
        val context = AndroidPlatformContext.appContext ?: return
        stopPlayer()
        this.volume = volume
        try {
            val file = File(context.cacheDir, "focus_sound_$key.mp3")
            if (!file.exists() || file.length() != audio.size.toLong()) file.writeBytes(audio)
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(file.absolutePath)
                isLooping = true
                setVolume(volume, volume)
                prepare()
                start()
            }
        } catch (_: Exception) {
            stopPlayer()
            return
        }
        // Only a real session (not the Settings preview) needs the foreground service.
        if (notice.title.isNotEmpty()) startService(context, notice) else stopService(context)
    }

    override fun setVolume(volume: Float) {
        this.volume = volume
        runCatching { player?.setVolume(volume, volume) }
    }

    override fun stop() {
        stopPlayer()
        AndroidPlatformContext.appContext?.let(::stopService)
    }

    private fun stopPlayer() {
        player?.let {
            runCatching { if (it.isPlaying) it.stop() }
            runCatching { it.release() }
        }
        player = null
    }

    private fun startService(context: Context, notice: FocusSoundNotice) {
        val intent = Intent(context, FocusSoundService::class.java)
            .putExtra(FocusSoundService.EXTRA_TITLE, notice.title)
            .putExtra(FocusSoundService.EXTRA_TEXT, notice.text)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
            serviceRunning = true
        } catch (_: Exception) {
            // Not allowed to start from the background: the sound still plays while the process lives.
        }
    }

    private fun stopService(context: Context) {
        if (!serviceRunning) return
        serviceRunning = false
        runCatching { context.stopService(Intent(context, FocusSoundService::class.java)) }
    }
}

actual fun createPlatformFocusSoundPlayer(): FocusSoundPlayer = AndroidFocusSoundPlayer()
