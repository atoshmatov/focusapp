package uz.toshmatov.focus.platform

/** Text of the "sound is playing" notification Android needs for its foreground service (iOS ignores it). */
data class FocusSoundNotice(val title: String, val text: String)

/**
 * Plays one looping audio clip. Android keeps playing in the background through a foreground service; iOS through an
 * AVAudioSession `playback` category (mixing with other apps' audio). All methods are safe to call repeatedly.
 */
interface FocusSoundPlayer {
    /** Starts looping [audio] (an mp3) at [volume] 0..1, replacing whatever was playing. [key] names the clip. */
    fun play(key: String, audio: ByteArray, volume: Float, notice: FocusSoundNotice)
    fun setVolume(volume: Float)
    fun stop()
}

expect fun createPlatformFocusSoundPlayer(): FocusSoundPlayer
