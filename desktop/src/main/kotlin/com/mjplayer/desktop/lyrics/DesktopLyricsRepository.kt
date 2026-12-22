package com.mjplayer.desktop.lyrics

import com.google.gson.JsonParser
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
        val parent = track.file.parentFile ?: return null
        val sibling = File(parent, track.file.nameWithoutExtension + ".lrc")
        return if (sibling.isFile) DesktopLyrics(syncedLrc = sibling.readText()) else null
    }

    /** Fetches LRCLIB search results; callers should cache the returned value in SQLite. */
    fun lookupOnline(track: DesktopTrack): DesktopLyrics? {
        val query = listOf(track.artist, track.title).filter { it.isNotBlank() }
            .joinToString(" ").let { URLEncoder.encode(it, StandardCharsets.UTF_8) }
        val request = HttpRequest.newBuilder(URI("https://lrclib.net/api/search?q=$query"))
            .timeout(Duration.ofSeconds(15))
            .header("User-Agent", "MJPlayer-Windows/1.0")
            .GET().build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) return null
        val results = JsonParser.parseString(response.body())
        if (!results.isJsonArray || results.asJsonArray.size() == 0) return null
        val best = results.asJsonArray.firstOrNull { item ->
            item.isJsonObject && item.asJsonObject.has("syncedLyrics") &&
                !item.asJsonObject.get("syncedLyrics").isJsonNull
        } ?: results.asJsonArray.first()
        if (!best.isJsonObject) return null
        val obj = best.asJsonObject
        fun field(name: String): String? =
            obj.get(name)?.takeUnless { it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
        val lyrics = DesktopLyrics(field("syncedLyrics"), field("plainLyrics"))
        return lyrics.takeIf { it.syncedLrc != null || it.plainText != null }
    }
}
