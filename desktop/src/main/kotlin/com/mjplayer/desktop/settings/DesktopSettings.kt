package com.mjplayer.desktop.settings

enum class DesktopTheme { DARK, LIGHT, SYSTEM, GLASS }

data class DesktopSettings(
    val theme: DesktopTheme = DesktopTheme.DARK,
    val glassAnimationSeconds: Int = 12,
    val resumeOnLaunch: Boolean = true,
    val pauseOnHeadphonesDisconnect: Boolean = false,
    val showRemainingTime: Boolean = false,
    val playbackRate: Float = 1.0f,
    val repeatMode: Int = 0,
    val shuffleEnabled: Boolean = false,
    val onlineLyricsEnabled: Boolean = true,
    val lyricsPreferSynced: Boolean = true,
    val lastTrackPath: String = "",
    val lastPositionMs: Long = 0L
) {
    init {
        require(glassAnimationSeconds in 4..60)
        require(playbackRate in 0.5f..2.0f)
        require(repeatMode in 0..2)
    }
}
