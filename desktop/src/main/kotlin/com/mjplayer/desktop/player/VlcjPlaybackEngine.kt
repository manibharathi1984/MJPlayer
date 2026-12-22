package com.mjplayer.desktop.player

import com.mjplayer.desktop.data.DesktopTrack
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.player.base.MediaPlayer

/**
 * VLC-backed desktop playback adapter.
 *
 * Requires a compatible 64-bit VLC installation (LibVLC) on the Windows machine.
 * The final installer must either bundle the matching LibVLC runtime or perform
 * a clear prerequisite check and explain how to install it.
 */
class VlcjPlaybackEngine : DesktopPlaybackEngine {
    private val factory = MediaPlayerFactory("--no-video-title-show", "--quiet")
    private val player: MediaPlayer = factory.mediaPlayers().newMediaPlayer()
    @Volatile private var closed = false

    override fun play(track: DesktopTrack) {
        check(!closed) { "Playback engine is closed" }
        require(track.exists) { "Media file no longer exists: ${track.path}" }
        if (!player.media().play(track.path)) {
            throw IllegalStateException("VLC could not open ${track.file.name}")
        }
    }

    override fun playUrl(url: String) {
        check(!closed) { "Playback engine is closed" }
        require(url.startsWith("https://") || url.startsWith("http://")) {
            "Only HTTP and HTTPS radio streams are supported"
        }
        if (!player.media().play(url)) {
            throw IllegalStateException("VLC could not open the stream")
        }
    }

    override fun pause() {
        if (!closed && player.status().isPlaying) player.controls().pause()
    }

    override fun resume() {
        if (!closed) player.controls().play()
    }

    override fun stop() {
        if (!closed) player.controls().stop()
    }

    override fun seekTo(positionMs: Long) {
        if (!closed && player.status().isSeekable) {
            player.controls().setTime(positionMs.coerceAtLeast(0L))
        }
    }

    override fun setVolume(percent: Int) {
        if (!closed) player.audio().setVolume(percent.coerceIn(0, 100))
    }

    override fun setPlaybackRate(rate: Float) {
        require(rate in 0.25f..4.0f)
        if (!closed) player.controls().setRate(rate)
    }

    override fun currentPositionMs(): Long =
        if (closed) 0L else player.status().time().coerceAtLeast(0L)

    override fun durationMs(): Long =
        if (closed) 0L else player.status().length().coerceAtLeast(0L)

    override fun isPlaying(): Boolean = !closed && player.status().isPlaying

    override fun close() {
        if (!closed) {
            closed = true
            player.controls().stop()
            player.release()
            factory.release()
        }
    }
}
