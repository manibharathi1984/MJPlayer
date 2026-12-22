package com.mjplayer.desktop.player

import com.mjplayer.desktop.data.DesktopTrack

/**
 * Platform boundary for Windows media playback. UI code must depend on this interface,
 * never on Android Media3 or JavaFX media classes.
 */
interface DesktopPlaybackEngine : AutoCloseable {
    fun play(track: DesktopTrack)
    fun playUrl(url: String)
    fun pause()
    fun resume()
    fun stop()
    fun seekTo(positionMs: Long)
    fun setVolume(percent: Int)
    fun setPlaybackRate(rate: Float)
    fun currentPositionMs(): Long
    fun durationMs(): Long
    fun isPlaying(): Boolean
    override fun close()
}
