package uz.toshmatov.focus.platform

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionMixWithOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.create

/**
 * Loops the clip with [AVAudioPlayer]. The `playback` audio session category with MixWithOthers lets it continue
 * with the screen locked / the app in the background (Info.plist `UIBackgroundModes: audio`) without cutting off the
 * user's own music or podcast.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosFocusSoundPlayer : FocusSoundPlayer {
    private var player: AVAudioPlayer? = null

    override fun play(key: String, audio: ByteArray, volume: Float, notice: FocusSoundNotice) {
        stopPlayer()
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, withOptions = AVAudioSessionCategoryOptionMixWithOthers, error = null)
        session.setActive(true, error = null)

        val data = audio.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = audio.size.toULong())
        }
        val created = AVAudioPlayer(data = data, error = null)
        created.numberOfLoops = -1 // loop forever
        created.volume = volume
        created.prepareToPlay()
        created.play()
        player = created
    }

    override fun setVolume(volume: Float) {
        player?.volume = volume
    }

    override fun stop() {
        stopPlayer()
        // Hand the audio session back so other apps' music can resume at full volume.
        AVAudioSession.sharedInstance().setActive(false, withOptions = 1uL /* NotifyOthersOnDeactivation */, error = null)
    }

    private fun stopPlayer() {
        player?.stop()
        player = null
    }
}

actual fun createPlatformFocusSoundPlayer(): FocusSoundPlayer = IosFocusSoundPlayer()
