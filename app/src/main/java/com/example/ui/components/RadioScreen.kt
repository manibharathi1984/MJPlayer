package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

private data class RadioStation(
    val name: String,
    val city: String,
    val frequency: String,
    val streamUrl: String
)

// Public community-listed streams. FM frequencies identify the terrestrial station;
// playback in MJ Player always uses the Internet stream, never a hardware tuner.
private val tamilFmStations = listOf(
    RadioStation("Hello FM", "Chennai", "106.4 MHz", "http://163.172.158.94:8048/;stream.mp3"),
    RadioStation("Radio Mirchi", "Chennai", "98.3 MHz", "http://163.172.158.94:8052/;stream.mp3"),
    RadioStation("BIG FM", "Chennai", "92.7 MHz", "http://163.172.158.94:8062/;stream.mp3"),
    RadioStation("FM Rainbow", "Chennai", "101.4 MHz", "http://163.172.158.94:8066/;stream.mp3"),
    RadioStation("Radio City", "Chennai", "91.1 MHz", "http://163.172.158.94:8064/;stream.mp3"),
    RadioStation("Suryan FM", "Chennai", "93.5 MHz", "http://104.238.193.114:7077/;stream.mp3")
)

@Composable
fun RadioScreen() {
    val context = LocalContext.current
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    playbackError = "இந்த நிலையத்தின் இணைய ஒலிபரப்பை தற்போது இயக்க முடியவில்லை."
                    isPlaying = false
                }
            })
        }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    val selected = selectedIndex?.let(tamilFmStations::get)
    LaunchedEffect(selectedIndex) {
        playbackError = null
        if (selected != null) {
            player.setMediaItem(MediaItem.fromUri(selected.streamUrl))
            player.prepare()
            player.play()
        } else {
            player.stop()
        }
    }

    BackHandler(enabled = selectedIndex != null) {
        selectedIndex = null
        playbackError = null
    }

    if (selected == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Internet Radio", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("Tamil Nadu FM stations · Live online",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tamilFmStations) { station ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedIndex = tamilFmStations.indexOf(station)
                        },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(48.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Radio, contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(26.dp))
                                }
                            }
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                Text(station.name, fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface)
                                Text("${station.city}  ·  ${station.frequency}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.PlayArrow, contentDescription = "Listen",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedIndex = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text("Radio Player", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(44.dp))
            Surface(
                modifier = Modifier.size(190.dp),
                shape = RoundedCornerShape(36.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Radio, contentDescription = null,
                        modifier = Modifier.size(100.dp),
                        tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(selected.name, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)
            Text("${selected.city}  ·  ${selected.frequency}",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Text(if (isPlaying) "LIVE" else "INTERNET RADIO",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            playbackError?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(30.dp))
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                IconButton(onClick = {
                    selectedIndex = ((selectedIndex ?: 0) - 1 + tamilFmStations.size) % tamilFmStations.size
                }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous station",
                        modifier = Modifier.size(32.dp))
                }
                Button(onClick = {
                    if (player.isPlaying) player.pause() else {
                        playbackError = null
                        if (player.mediaItemCount == 0) {
                            player.setMediaItem(MediaItem.fromUri(selected.streamUrl))
                            player.prepare()
                        }
                        player.play()
                    }
                }, modifier = Modifier.size(76.dp), shape = RoundedCornerShape(50)) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = {
                    selectedIndex = ((selectedIndex ?: 0) + 1) % tamilFmStations.size
                }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next station",
                        modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}
