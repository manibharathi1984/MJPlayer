package com.mjplayer.desktop.data

import java.io.File

enum class MediaKind { AUDIO, VIDEO }

data class DesktopTrack(
    val id: String,
    val path: String,
    val title: String,
    val artist: String = "Unknown artist",
    val album: String = "Unknown album",
    val durationMs: Long = 0L,
    val dateAdded: Long = System.currentTimeMillis(),
    val kind: MediaKind = MediaKind.AUDIO,
    val favorite: Boolean = false
) {
    val file: File get() = File(path)
    val exists: Boolean get() = file.isFile
    val formattedDuration: String
        get() {
            val seconds = durationMs.coerceAtLeast(0) / 1000
            return "%02d:%02d".format(seconds / 60, seconds % 60)
        }

    companion object {
        private val videoExtensions = setOf("mp4", "mkv", "avi", "mov", "wmv", "webm", "m4v", "ts")
        fun fromFile(file: File): DesktopTrack {
            val ext = file.extension.lowercase()
            return DesktopTrack(
                id = file.absoluteFile.normalize().path.hashCode().toString(),
                path = file.absoluteFile.normalize().path,
                title = file.nameWithoutExtension,
                kind = if (ext in videoExtensions) MediaKind.VIDEO else MediaKind.AUDIO
            )
        }
    }
}
