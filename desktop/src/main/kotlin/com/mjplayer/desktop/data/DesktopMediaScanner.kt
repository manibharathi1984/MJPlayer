package com.mjplayer.desktop.data

import java.io.File

class DesktopMediaScanner {
    private val audio = setOf("mp3", "flac", "wav", "aac", "m4a", "ogg", "opus", "wma", "aiff")
    private val video = setOf("mp4", "mkv", "avi", "mov", "wmv", "webm", "m4v", "ts", "mpg", "mpeg")

    fun scan(roots: Collection<File>): List<DesktopTrack> {
        val found = LinkedHashMap<String, DesktopTrack>()
        roots.filter { it.exists() }.forEach { root ->
            val files = if (root.isFile) sequenceOf(root) else root.walkTopDown().filter { it.isFile }
            files.filter { it.extension.lowercase() in audio || it.extension.lowercase() in video }
                .forEach { file ->
                    val track = DesktopTrack.fromFile(file)
                    found[track.path.lowercase()] = track
                }
        }
        return found.values.toList()
    }
}
