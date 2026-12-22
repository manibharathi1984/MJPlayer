package com.mjplayer.desktop.data

import java.io.File
import java.sql.Connection
import java.sql.DriverManager

/**
 * Desktop-owned persistence. Android Room entities are deliberately not reused:
 * Windows stores canonical file paths and its own schema in the user's app-data folder.
 */
class DesktopLibraryDatabase(databaseFile: File) : AutoCloseable {
    private val connection: Connection

    init {
        databaseFile.parentFile?.mkdirs()
        Class.forName("org.sqlite.JDBC")
        connection = DriverManager.getConnection("jdbc:sqlite:${databaseFile.absolutePath}")
        connection.createStatement().use { statement ->
            statement.execute("PRAGMA foreign_keys = ON")
            statement.execute("PRAGMA journal_mode = WAL")
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tracks (
                    id TEXT PRIMARY KEY, path TEXT NOT NULL UNIQUE, title TEXT NOT NULL,
                    artist TEXT NOT NULL DEFAULT 'Unknown artist',
                    album TEXT NOT NULL DEFAULT 'Unknown album',
                    duration_ms INTEGER NOT NULL DEFAULT 0,
                    date_added INTEGER NOT NULL,
                    kind TEXT NOT NULL,
                    favorite INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent())
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS playlists (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    created_at INTEGER NOT NULL
                )
            """.trimIndent())
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS playlist_tracks (
                    playlist_id INTEGER NOT NULL REFERENCES playlists(id) ON DELETE CASCADE,
                    track_id TEXT NOT NULL REFERENCES tracks(id) ON DELETE CASCADE,
                    sort_order INTEGER NOT NULL,
                    PRIMARY KEY (playlist_id, track_id)
                )
            """.trimIndent())
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS play_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    track_id TEXT NOT NULL, played_at INTEGER NOT NULL,
                    listened_ms INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent())
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS playback_queue (
                    position INTEGER PRIMARY KEY, track_id TEXT NOT NULL
                )
            """.trimIndent())
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS lyrics_cache (
                    track_id TEXT PRIMARY KEY, synced_lrc TEXT, plain_text TEXT,
                    source TEXT NOT NULL, fetched_at INTEGER NOT NULL
                )
            """.trimIndent())
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS app_settings (
                    setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL
                )
            """.trimIndent())
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_history_played_at ON play_history(played_at DESC)")
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_playlist_tracks_order ON playlist_tracks(playlist_id, sort_order)")
        }
    }

    @Synchronized
    fun upsertTracks(tracks: List<DesktopTrack>) {
        connection.prepareStatement("""
            INSERT INTO tracks(id,path,title,artist,album,duration_ms,date_added,kind,favorite)
            VALUES(?,?,?,?,?,?,?,?,?)
            ON CONFLICT(path) DO UPDATE SET title=excluded.title, kind=excluded.kind
        """.trimIndent()).use { ps ->
            tracks.forEach { t ->
                ps.setString(1, t.id); ps.setString(2, t.path); ps.setString(3, t.title)
                ps.setString(4, t.artist); ps.setString(5, t.album); ps.setLong(6, t.durationMs)
                ps.setLong(7, t.dateAdded); ps.setString(8, t.kind.name); ps.setInt(9, if (t.favorite) 1 else 0)
                ps.addBatch()
            }
            ps.executeBatch()
        }
    }

    @Synchronized
    fun allTracks(): List<DesktopTrack> = connection.createStatement().use { st ->
        st.executeQuery("SELECT * FROM tracks ORDER BY date_added DESC").use { rs ->
            buildList {
                while (rs.next()) add(
                    DesktopTrack(
                        id = rs.getString("id"), path = rs.getString("path"),
                        title = rs.getString("title"), artist = rs.getString("artist"),
                        album = rs.getString("album"), durationMs = rs.getLong("duration_ms"),
                        dateAdded = rs.getLong("date_added"),
                        kind = MediaKind.valueOf(rs.getString("kind")),
                        favorite = rs.getInt("favorite") != 0
                    )
                )
            }
        }
    }


    @Synchronized
    fun createPlaylist(name: String): Long {
        require(name.isNotBlank()) { "Playlist name cannot be empty" }
        connection.prepareStatement(
            "INSERT INTO playlists(name,created_at) VALUES(?,?)",
            java.sql.Statement.RETURN_GENERATED_KEYS
        ).use { ps ->
            ps.setString(1, name.trim()); ps.setLong(2, System.currentTimeMillis())
            ps.executeUpdate()
            ps.generatedKeys.use { keys -> if (keys.next()) return keys.getLong(1) }
        }
        error("Playlist was not created")
    }

    @Synchronized
    fun playlists(): List<Pair<Long, String>> =
        connection.createStatement().use { st ->
            st.executeQuery("SELECT id,name FROM playlists ORDER BY name COLLATE NOCASE").use { rs ->
                buildList { while (rs.next()) add(rs.getLong(1) to rs.getString(2)) }
            }
        }

    @Synchronized
    fun addToPlaylist(playlistId: Long, trackId: String) {
        connection.prepareStatement("""
            INSERT OR IGNORE INTO playlist_tracks(playlist_id,track_id,sort_order)
            SELECT ?, ?, COALESCE(MAX(sort_order)+1,0) FROM playlist_tracks WHERE playlist_id=?
        """.trimIndent()).use {
            it.setLong(1, playlistId); it.setString(2, trackId); it.setLong(3, playlistId)
            it.executeUpdate()
        }
    }

    @Synchronized
    fun playlistTrackIds(playlistId: Long): List<String> =
        connection.prepareStatement(
            "SELECT track_id FROM playlist_tracks WHERE playlist_id=? ORDER BY sort_order"
        ).use { ps ->
            ps.setLong(1, playlistId)
            ps.executeQuery().use { rs -> buildList { while (rs.next()) add(rs.getString(1)) } }
        }

    @Synchronized
    fun recentHistory(limit: Int = 100): List<String> =
        connection.prepareStatement(
            "SELECT track_id FROM play_history ORDER BY played_at DESC LIMIT ?"
        ).use { ps ->
            ps.setInt(1, limit.coerceIn(1, 1000))
            ps.executeQuery().use { rs -> buildList { while (rs.next()) add(rs.getString(1)) } }
        }

    @Synchronized
    fun replaceQueue(trackIds: List<String>) {
        connection.autoCommit = false
        try {
            connection.createStatement().use { it.executeUpdate("DELETE FROM playback_queue") }
            connection.prepareStatement(
                "INSERT INTO playback_queue(position,track_id) VALUES(?,?)"
            ).use { ps ->
                trackIds.forEachIndexed { index, id ->
                    ps.setInt(1, index); ps.setString(2, id); ps.addBatch()
                }
                ps.executeBatch()
            }
            connection.commit()
        } catch (error: Exception) {
            connection.rollback()
            throw error
        } finally {
            connection.autoCommit = true
        }
    }

    @Synchronized
    fun queueTrackIds(): List<String> =
        connection.createStatement().use { st ->
            st.executeQuery("SELECT track_id FROM playback_queue ORDER BY position").use { rs ->
                buildList { while (rs.next()) add(rs.getString(1)) }
            }
        }

    @Synchronized
    fun setFavorite(trackId: String, favorite: Boolean) {
        connection.prepareStatement("UPDATE tracks SET favorite=? WHERE id=?").use {
            it.setInt(1, if (favorite) 1 else 0); it.setString(2, trackId); it.executeUpdate()
        }
    }

    @Synchronized
    fun recordPlay(trackId: String, listenedMs: Long = 0L) {
        connection.prepareStatement("INSERT INTO play_history(track_id,played_at,listened_ms) VALUES(?,?,?)").use {
            it.setString(1, trackId); it.setLong(2, System.currentTimeMillis())
            it.setLong(3, listenedMs); it.executeUpdate()
        }
    }

    @Synchronized
    fun setSetting(key: String, value: String) {
        connection.prepareStatement("""
            INSERT INTO app_settings(setting_key,setting_value) VALUES(?,?)
            ON CONFLICT(setting_key) DO UPDATE SET setting_value=excluded.setting_value
        """.trimIndent()).use { it.setString(1, key); it.setString(2, value); it.executeUpdate() }
    }

    @Synchronized
    fun getSetting(key: String): String? =
        connection.prepareStatement("SELECT setting_value FROM app_settings WHERE setting_key=?").use {
            it.setString(1, key)
            it.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
        }

    @Synchronized
    override fun close() = connection.close()
}
