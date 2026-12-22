package com.mjplayer.desktop

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import javafx.util.Duration
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

private data class MediaTrack(val file: File) {
    val title: String get() = file.nameWithoutExtension
    val isVideo: Boolean get() = file.extension.lowercase() in setOf("mp4", "m4v", "mov", "m4a")
}

private val bg = Color(0xFF090D14)
private val panel = Color(0xFF151C28)
private val accent = Color(0xFF38D9C5)

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "MJ Player", onKeyEvent = { false }) {
        MaterialTheme(colorScheme = darkColorScheme(
            primary = accent, background = bg, surface = panel,
            onPrimary = Color(0xFF071310), onBackground = Color(0xFFF4F6FA),
            onSurface = Color(0xFFF4F6FA)
        )) {
            MJPlayerDesktop()
        }
    }
}

@Composable
private fun MJPlayerDesktop() {
    LaunchedEffect(Unit) {
        try { Platform.startup { } } catch (_: IllegalStateException) { }
        Platform.setImplicitExit(false)
    }
    val tracks = remember { mutableStateListOf<MediaTrack>() }
    var selected by remember { mutableStateOf<MediaTrack?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf("Home") }
    var position by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableFloatStateOf(1f) }
    var status by remember { mutableStateOf("Choose audio or video files to begin") }

    fun openFiles() {
        val chooser = JFileChooser().apply {
            isMultiSelectionEnabled = true
            fileFilter = FileNameExtensionFilter("Media files", "mp3", "wav", "aac", "m4a", "mp4", "m4v", "mov")
        }
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            chooser.selectedFiles.forEach { file ->
                if (tracks.none { it.file.absolutePath == file.absolutePath }) tracks.add(MediaTrack(file))
            }
            status = "${tracks.size} media files in library"
        }
    }

    fun play(track: MediaTrack) {
        selected = track
        status = "Loading: ${track.title}"
        Platform.runLater {
            try {
                player?.stop()
                player?.dispose()
                val media = Media(track.file.toURI().toString())
                player = MediaPlayer(media).also { p ->
                    p.setOnReady {
                        duration = p.totalDuration.toSeconds().toFloat().coerceAtLeast(1f)
                        p.play()
                        playing = true
                        status = "Playing: ${track.title}"
                    }
                    p.setOnError { status = p.error?.message ?: "Playback error"; playing = false }
                    p.currentTimeProperty().addListener { _, _, value ->
                        if (duration > 0f) position = (value.toSeconds().toFloat() / duration).coerceIn(0f, 1f)
                    }
                }
            } catch (e: Exception) {
                status = "Cannot play this file: ${e.message}"
                playing = false
            }
        }
    }

    Row(Modifier.fillMaxSize().background(bg)) {
        Column(Modifier.width(218.dp).fillMaxHeight().background(panel).padding(18.dp)) {
            Text("MJ Player", fontSize = 27.sp, color = accent)
            Text("WINDOWS EDITION", fontSize = 10.sp, color = Color.LightGray)
            Spacer(Modifier.height(30.dp))
            listOf("Home", "Audio", "Video", "Playlists", "FM Radio", "Settings").forEach { item ->
                NavigationDrawerItem(
                    label = { Text(item) },
                    selected = page == item,
                    onClick = { page = item },
                    icon = { Icon(when(item) {
                        "Home" -> Icons.Default.Home
                        "Audio" -> Icons.Default.MusicNote
                        "Video" -> Icons.Default.Movie
                        "Playlists" -> Icons.Default.QueueMusic
                        "FM Radio" -> Icons.Default.Radio
                        else -> Icons.Default.Settings
                    }, null) },
                    modifier = Modifier.padding(vertical = 3.dp),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = accent.copy(alpha = .16f),
                        selectedTextColor = accent,
                        selectedIconColor = accent
                    )
                )
            }
            Spacer(Modifier.weight(1f))
            Text("Local media library", color = Color.Gray, fontSize = 11.sp)
        }
        Column(Modifier.weight(1f).fillMaxHeight().padding(26.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(page, fontSize = 30.sp)
                    Text("Your music. Your moments.", color = Color.Gray, fontSize = 12.sp)
                }
                Button(onClick = ::openFiles) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Add media") }
            }
            Spacer(Modifier.height(22.dp))
            if (page == "FM Radio") {
                Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp)) {
                        Icon(Icons.Default.Radio, null, tint = accent, modifier = Modifier.size(34.dp))
                        Text("Internet Radio", fontSize = 22.sp)
                        Text("FM streaming station integration is being prepared for the Windows build.", color = Color.LightGray)
                    }
                }
            } else if (page == "Settings") {
                Text("MJ Player Windows Edition", fontSize = 20.sp)
                Text("Dark glass-inspired desktop interface", color = Color.LightGray)
                Text("Media playback depends on Windows-supported JavaFX codecs.", color = Color.Gray)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoTile("Library", tracks.size.toString(), Modifier.weight(1f))
                    InfoTile("Audio", tracks.count { !it.isVideo }.toString(), Modifier.weight(1f))
                    InfoTile("Video", tracks.count { it.isVideo }.toString(), Modifier.weight(1f))
                }
                Spacer(Modifier.height(18.dp))
                Text(if (page == "Video") "Videos" else if (page == "Audio") "Songs" else "Recently added", fontSize = 19.sp)
                Spacer(Modifier.height(8.dp))
                val visible = when(page) {
                    "Audio" -> tracks.filterNot { it.isVideo }
                    "Video" -> tracks.filter { it.isVideo }
                    else -> tracks.toList()
                }
                if (visible.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No media yet. Select Add media to scan files.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(visible) { track ->
                            Row(
                                Modifier.fillMaxWidth().background(panel, RoundedCornerShape(12.dp))
                                    .clickable { play(track) }.padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(if(track.isVideo) Icons.Default.Movie else Icons.Default.MusicNote, null, tint = accent)
                                Spacer(Modifier.width(12.dp))
                                Text(track.title, Modifier.weight(1f), maxLines = 1)
                                IconButton(onClick = { play(track) }) { Icon(Icons.Default.PlayArrow, "Play", tint = accent) }
                            }
                        }
                    }
                }
            }
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, null, tint = accent)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(selected?.title ?: "Nothing playing", maxLines = 1)
                            Text(status, color = Color.Gray, fontSize = 11.sp, maxLines = 1)
                        }
                        IconButton(onClick = {
                            player?.let { p ->
                                Platform.runLater {
                                    if (playing) p.pause() else p.play()
                                    playing = !playing
                                }
                            }
                        }) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause", tint = accent) }
                        IconButton(onClick = { Platform.runLater { player?.stop(); playing = false } }) {
                            Icon(Icons.Default.Stop, "Stop")
                        }
                    }
                    Slider(value = position, onValueChange = { position = it }, onValueChangeFinished = {
                        player?.seek(Duration.seconds((position * duration).toDouble()))
                    })
                }
            }
        }
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(value, color = accent, fontSize = 25.sp)
            Text(label, color = Color.LightGray, fontSize = 12.sp)
        }
    }
}
