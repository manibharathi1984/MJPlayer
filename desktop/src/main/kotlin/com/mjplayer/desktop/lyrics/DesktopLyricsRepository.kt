package com.mjplayer.desktop.lyrics

import com.mjplayer.desktop.data.DesktopTrack
import java.io.File
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration

data class DesktopLyrics(val syncedLrc: String? = null, val plainText: String? = null)

class DesktopLyricsRepository(
    private val http: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10)).build()
) {
    fun findLocal(track: DesktopTrack): DesktopLyrics? {
        val sibling = File(track.file.parentFile, track.file.nameWithoutExtension + ".lrc")
        if (sibling.isFile) return DesktopLyrics(syncedLrc = sibling.readText())
        return null
    }

    /**
     * LRCLIB search endpoint. Results are parsed without a JSON dependency because only
     * the synced/plain lyric fields are required by this desktop adapter.
     */
    fun lookupOnline(track: DesktopTrack): DesktopLyrics? {
        val query = listOf(track.artist, track.title).filter { it.isNotBlank() }
            .joinToString(" ").let { URLEncoder.encode(it, StandardCharsets.UTF_8) }
        val request = HttpRequest.newBuilder(URI("https://lrclib.net/api/search?q=$query"))
            .timeout(Duration.ofSeconds(15))
            .header("User-Agent", "MJPlayer-Windows/1.0")
            .GET().build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) return null
        val body = response.body()
        val synced = Regex("\"syncedLyrics\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
            .find(body)?.groupValues?.get(1)?.replace("\\n", "\n")?.replace("\\r", "\r")?.replace("\\\"", "\"")
        val plain = Regex("\"plainLyrics\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
            .find(body)?.groupValues?.get(1)?.replace("\\n", "\n")?.replace("\\r", "\r")?.replace("\\\"", "\"")
        return if (synced.isNullOrBlank() && plain.isNullOrBlank()) null else DesktopLyrics(synced, plain)
    }
}
