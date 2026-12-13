package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.buttonContentColorFor

data class RadioStation(
    val name: String,
    val city: String,
    val frequency: String,
    val streamUrls: List<String>
)

private val oldCommunityStreams = "http://163.172.158.94"
private const val currentTamilStreamHost = "https://tamil.crabdance.com:8002"
private const val legacyTamilStreamHost = "http://radios.crabdance.com:8002"
val tamilFmStations = listOf(
    RadioStation("Hello FM", "Chennai", "106.4 MHz",
        listOf("$currentTamilStreamHost/3", "$legacyTamilStreamHost/3", "$oldCommunityStreams:8048/;stream.mp3")),
    RadioStation("Radio Mirchi", "Chennai", "98.3 MHz",
        listOf("$currentTamilStreamHost/1", "$legacyTamilStreamHost/1", "$oldCommunityStreams:8052/;stream.mp3")),
    RadioStation("BIG FM", "Chennai", "92.7 MHz",
        listOf("$currentTamilStreamHost/4", "$oldCommunityStreams:8062/;stream.mp3")),
    RadioStation("FM Rainbow", "Chennai", "101.4 MHz",
        listOf("$oldCommunityStreams:8066/;stream.mp3")),
    RadioStation("Radio City", "Chennai", "91.1 MHz",
        listOf("$oldCommunityStreams:8064/;stream.mp3")),
    RadioStation("Suryan FM", "Chennai", "93.5 MHz",
        listOf("$currentTamilStreamHost/2", "$legacyTamilStreamHost/2", "http://104.238.193.114:7077/;stream.mp3"))
)

@Composable
fun RadioScreen(
    initialStationIndex: Int? = null,
    onInitialStationConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedIndex by remember { mutableStateOf(initialStationIndex) }
    var streamAttemptIndex by remember { mutableStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    val accent = LocalAccentColor.current

    val player = remember {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("MJ Player Android")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()
            .apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                        .build(),
                    true
                )
                setHandleAudioBecomingNoisy(true)
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        isPlaying = playing
                    }

                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        val station = selectedIndex?.let(tamilFmStations::getOrNull)
                        if (station != null && streamAttemptIndex < station.streamUrls.lastIndex) {
                            streamAttemptIndex += 1
                        } else {
                            playbackError = "இந்த FM-ன் இணைய ஒலிபரப்பு இணைப்பு கிடைக்கவில்லை. பின்னர் மீண்டும் முயற்சிக்கவும்."
                            isPlaying = false
                        }
                    }
                })
            }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    val selected = selectedIndex?.let(tamilFmStations::getOrNull)
    LaunchedEffect(initialStationIndex) {
        if (initialStationIndex != null) {
            selectedIndex = initialStationIndex.coerceIn(tamilFmStations.indices)
            streamAttemptIndex = 0
            playbackError = null
            onInitialStationConsumed()
        }
    }
    LaunchedEffect(selectedIndex, streamAttemptIndex) {
        playbackError = null
        if (selected != null) {
            val stream = selected.streamUrls.getOrNull(streamAttemptIndex)
            if (stream != null) {
                player.setMediaItem(MediaItem.fromUri(stream))
                player.prepare()
                player.playWhenReady = true
            } else {
                playbackError = "இந்த FM-க்கு தற்போது வேலை செய்யும் இணைய ஒலிபரப்பு இணைப்பு இல்லை."
                player.stop()
            }
        } else {
            player.stop()
            isPlaying = false
        }
    }

    fun chooseStation(index: Int) {
        streamAttemptIndex = 0
        playbackError = null
        selectedIndex = index
    }

    BackHandler(enabled = selectedIndex != null) { selectedIndex = null }

    if (selected == null) {
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Internet Radio", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = PrimaryText)
            Text("Tamil Nadu FM stations · Live online",
                style = MaterialTheme.typography.bodyMedium, color = SecondaryText)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tamilFmStations, key = { it.name }) { station ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            chooseStation(tamilFmStations.indexOf(station))
                        },
                        colors = CardDefaults.cardColors(containerColor = TerminalRaisedPanel),
                        border = BorderStroke(1.dp, TerminalBorder),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.14f), modifier = Modifier.size(48.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Radio, contentDescription = null,
                                        tint = accent, modifier = Modifier.size(26.dp))
                                }
                            }
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                Text(station.name, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                                Text("${station.city}  ·  ${station.frequency}",
                                    style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                            }
                            Icon(Icons.Default.PlayArrow, contentDescription = "Listen", tint = accent)
                        }
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = { selectedIndex = null },
                        modifier = Modifier.align(Alignment.CenterStart)) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryText)
                    }
                    Text("NOW PLAYING", color = PrimaryText, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium, letterSpacing = 1.1.sp)
                }
                Spacer(Modifier.height(18.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 22.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, TerminalBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Radio, contentDescription = null,
                            modifier = Modifier.size(112.dp), tint = accent)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(selected.name, color = PrimaryText, style = MaterialTheme.typography.headlineSmall,
                        fontSize = 25.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${selected.city} · ${selected.frequency}", color = SecondaryText,
                        style = MaterialTheme.typography.bodyLarge, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(30.dp), color = accent.copy(alpha = 0.14f)) {
                            Text(if (isPlaying) "LIVE" else "INTERNET RADIO",
                                color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                        }
                        if (playbackError != null) {
                            Text(playbackError!!, color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 10.dp).weight(1f))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 24.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { chooseStation(((selectedIndex ?: 0) - 1 + tamilFmStations.size) % tamilFmStations.size) },
                    modifier = Modifier.weight(1f).height(64.dp),
                    shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous station",
                            tint = PrimaryText, modifier = Modifier.size(32.dp))
                    }
                }
                Surface(
                    onClick = {
                        if (player.isPlaying) player.pause() else {
                            val shouldRetry = playbackError != null || player.mediaItemCount == 0
                            playbackError = null
                            if (shouldRetry) {
                                streamAttemptIndex = 0
                                player.setMediaItem(MediaItem.fromUri(selected.streamUrls.first()))
                                player.prepare()
                            }
                            player.play()
                        }
                    },
                    modifier = Modifier.weight(1.35f).height(68.dp),
                    shape = RoundedCornerShape(26.dp), color = accent
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = buttonContentColorFor(accent), modifier = Modifier.size(36.dp))
                    }
                }
                Surface(
                    onClick = { chooseStation(((selectedIndex ?: 0) + 1) % tamilFmStations.size) },
                    modifier = Modifier.weight(1f).height(64.dp),
                    shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next station",
                            tint = PrimaryText, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }
    }
}
