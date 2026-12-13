package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.consume
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import com.example.service.PlaybackService
import kotlinx.coroutines.delay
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
    val streamUrls: List<String>,
    val category: String = "Private FM"
) {
    val key: String get() = "$name|$city"
}

private val oldCommunityStreams = "http://163.172.158.94"
private const val currentTamilStreamHost = "https://tamil.crabdance.com:8002"
private const val legacyTamilStreamHost = "http://radios.crabdance.com:8002"

private fun air(name: String, city: String, stream: String) = RadioStation(
    name, city, "Online", listOf(stream), "Akashvani"
)

val tamilFmStations = listOf(
    RadioStation("Suryan FM", "Chennai", "93.5 MHz", listOf("$currentTamilStreamHost/2", "$legacyTamilStreamHost/2", "http://104.238.193.114:7077/;stream.mp3")),
    RadioStation("Radio Mirchi", "Chennai", "98.3 MHz", listOf("$currentTamilStreamHost/1", "$legacyTamilStreamHost/1", "$oldCommunityStreams:8052/;stream.mp3", "http://51.222.87.239:7200/1")),
    RadioStation("Hello FM", "Chennai", "106.4 MHz", listOf("$currentTamilStreamHost/3", "$legacyTamilStreamHost/3", "$oldCommunityStreams:8048/;stream.mp3")),
    RadioStation("BIG FM", "Chennai", "92.7 MHz", listOf("$currentTamilStreamHost/4", "$oldCommunityStreams:8062/;stream.mp3", "http://51.222.87.239:7200/3")),
    RadioStation("Radio City", "Chennai", "91.1 MHz", listOf("$oldCommunityStreams:8064/;stream.mp3", "http://51.222.87.239:7200/2")),
    air("Akashvani Tamil Nadu", "Tamil Nadu", "https://radio.wavespb.com/live/d533f2af4f49bd6f/d533f2af4f49bd6f.m3u8"),
    air("FM Gold Chennai", "Chennai", "https://radio.wavespb.com/live/84ad819b3f45dc08/84ad819b3f45dc08.m3u8"),
    air("FM Rainbow Chennai", "Chennai", "https://radio.wavespb.com/live/b20ff2fc0bb34b3d/b20ff2fc0bb34b3d.m3u8"),
    air("VB Tamil Chennai", "Chennai", "https://radio.wavespb.com/live/f893db91dedcb4ab/f893db91dedcb4ab.m3u8"),
    air("Akashvani Coimbatore", "Coimbatore", "https://radio.wavespb.com/live/a6eec8ec7d6ee49d/a6eec8ec7d6ee49d.m3u8"),
    air("FM Rainbow Coimbatore", "Coimbatore", "https://radio.wavespb.com/live/3622d8d5aa1809b2/3622d8d5aa1809b2.m3u8"),
    air("Akashvani Dharmapuri", "Dharmapuri", "https://radio.wavespb.com/live/36378083c1be092b/36378083c1be092b.m3u8"),
    air("Akashvani Kodaikanal", "Kodaikanal", "https://radio.wavespb.com/live/eef8fc0421c2cc48/eef8fc0421c2cc48.m3u8"),
    air("Akashvani Madurai", "Madurai", "https://radio.wavespb.com/live/5c28fdbb318c1f13/5c28fdbb318c1f13.m3u8"),
    air("Akashvani Madurai FM", "Madurai", "https://radio.wavespb.com/live/f910c4cf0415b953/f910c4cf0415b953.m3u8"),
    air("FM Nagercoil Kumari", "Nagercoil", "https://radio.wavespb.com/live/10c64309264eb009/10c64309264eb009.m3u8"),
    air("Akashvani Ooty", "Ooty", "https://radio.wavespb.com/live/e2ac3971fdada7d1/e2ac3971fdada7d1.m3u8"),
    air("Akashvani Tiruchirappalli", "Tiruchirappalli", "https://radio.wavespb.com/live/bd8f073da8cde368/bd8f073da8cde368.m3u8"),
    air("Akashvani Tiruchirappalli FM", "Tiruchirappalli", "https://radio.wavespb.com/live/340834aaac8e1081/340834aaac8e1081.m3u8"),
    air("Akashvani Tirunelveli", "Tirunelveli", "https://radio.wavespb.com/live/ee7f2a29ab3b6bf9/ee7f2a29ab3b6bf9.m3u8"),
    air("FM Rainbow Tirunelveli", "Tirunelveli", "https://radio.wavespb.com/live/a8b9f00a52568fbd/a8b9f00a52568fbd.m3u8")
)

@Composable
fun RadioScreen(
    initialStationIndex: Int? = null,
    onInitialStationConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val accent = LocalAccentColor.current
    val red = Color(0xFFE83A0B)
    var selectedIndex by remember { mutableStateOf(initialStationIndex ?: tamilFmStations.indexOfFirst { it.name == "Radio Mirchi" }.coerceAtLeast(0)) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isPlaying by remember { mutableStateOf(false) }
    var radioEnabled by remember { mutableStateOf(false) }
    val livePulse = rememberInfiniteTransition(label = "livePulse").animateFloat(initialValue = 0.35f, targetValue = 1f, animationSpec = infiniteRepeatable(animation = tween(700), repeatMode = RepeatMode.Reverse), label = "livePulseAlpha").value
    var playbackError by remember { mutableStateOf<String?>(null) }
    var service by remember { mutableStateOf(PlaybackService.instance) }
    val player = service?.player
    val selected = tamilFmStations.getOrNull(selectedIndex)
    val categories = listOf("All", "Akashvani", "Private FM")
    val matchingStations = tamilFmStations.filter { station ->
        (selectedCategory == "All" || station.category == selectedCategory) &&
            (searchQuery.isBlank() || station.name.contains(searchQuery, ignoreCase = true) ||
                station.city.contains(searchQuery, ignoreCase = true))
    }
    val tunerStations = matchingStations.ifEmpty { tamilFmStations }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing && service?.isRadioActive() == true
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                isPlaying = false
                playbackError = "Connection unavailable. Trying an alternate stream..."
            }
        }
        player?.addListener(listener)
        onDispose { player?.removeListener(listener) }
    }

    LaunchedEffect(service) {
        isPlaying = service?.isRadioActive() == true && service?.player?.isPlaying == true
        radioEnabled = service?.isRadioActive() == true
    }

    LaunchedEffect(Unit) {
        RadioStationStore.load(context)
        while (service == null) {
            delay(100)
            service = PlaybackService.instance
        }
    }

    LaunchedEffect(initialStationIndex) {
        if (initialStationIndex != null) {
            selectedIndex = initialStationIndex.coerceIn(tamilFmStations.indices)
            onInitialStationConsumed()
        }
    }

    fun chooseStation(index: Int) {
        selectedIndex = index.coerceIn(tamilFmStations.indices)
        playbackError = null
        searchOpen = false
        searchQuery = ""
        RadioStationStore.recordRecent(context, tamilFmStations[selectedIndex].key)
        if (radioEnabled) {
            val station = tamilFmStations[selectedIndex]
            if (station.streamUrls.isNotEmpty()) service?.playRadioStation(station.name, station.city, station.streamUrls)
            else playbackError = "This station stream is currently unavailable."
        }
    }

    val latestSelectedIndex by rememberUpdatedState(selectedIndex)
    val latestTunerStations by rememberUpdatedState(tunerStations)
    val latestChooseStation by rememberUpdatedState<(Int) -> Unit> { index -> chooseStation(index) }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        searchQuery = ""
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                .padding(horizontal = if (isLandscape) 14.dp else 22.dp,
                    vertical = if (isLandscape) 5.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Row(Modifier.fillMaxWidth().height(if (isLandscape) 34.dp else 52.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("RADIO", color = PrimaryText, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { searchOpen = !searchOpen; searchQuery = "" }) {
                Icon(if (searchOpen) Icons.Default.ArrowBack else Icons.Default.Search,
                    contentDescription = if (searchOpen) "Close search" else "Search radio stations",
                    tint = PrimaryText, modifier = Modifier.size(26.dp))
            }
        }

        if (searchOpen) {
            androidx.compose.material3.OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("Search radio station") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )
            Spacer(Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(matchingStations, key = { it.key }) { station ->
                    Surface(onClick = { chooseStation(tamilFmStations.indexOf(station)) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(station.name, color = PrimaryText, fontWeight = FontWeight.SemiBold)
                            Text("${station.city} · ${station.frequency}", color = SecondaryText,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                categories.forEach { category ->
                    val active = selectedCategory == category
                    Surface(onClick = {
                        selectedCategory = category
                        if (category != "All") {
                            val first = tamilFmStations.indexOfFirst { it.category == category }
                            if (first >= 0 && selected?.category != category) chooseStation(first)
                        }
                    }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(28.dp),
                        color = if (active) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
                        border = BorderStroke(1.dp, if (active) accent else TerminalBorder)) {
                        Box(Modifier.padding(horizontal = 4.dp, vertical = if (isLandscape) 7.dp else 12.dp),
                            contentAlignment = Alignment.Center) {
                            Text(category, color = if (active) PrimaryText else SecondaryText,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(if (isLandscape) 16.dp else 22.dp))
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Text(selected?.name ?: "Radio Station", color = PrimaryText,
                        style = MaterialTheme.typography.titleLarge, fontSize = if (isLandscape) 24.sp else 29.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(3.dp))
                    Text(selected?.let { "${it.city} · ${it.frequency}" } ?: "Tamil Internet Radio",
                        color = SecondaryText, fontSize = if (isLandscape) 14.sp else 16.sp,
                        style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(if (isLandscape) 8.dp else 12.dp))
                    if (radioEnabled) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Box(Modifier.size(if (isLandscape) 7.dp else 9.dp)
                                .background(Color(0xFF22C55E).copy(alpha = livePulse), CircleShape))
                            Spacer(Modifier.width(8.dp))
                            Text("LIVE", color = Color(0xFF22C55E).copy(alpha = livePulse),
                                fontSize = if (isLandscape) 13.sp else 15.sp,
                                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        }
                    }
                    if (playbackError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(playbackError!!, color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(if (isLandscape) 12.dp else 18.dp))
                    val currentTunerPosition = tunerStations.indexOfFirst {
                        tamilFmStations.indexOf(it) == selectedIndex
                    }.coerceAtLeast(0)
                    Column(
                        modifier = Modifier.fillMaxWidth().height(if (isLandscape) 214.dp else 286.dp)
                            .pointerInput(selectedCategory, searchQuery) {
                                // Observe at Initial pass so child Surface(onClick) handlers cannot
                                // consume the vertical movement before the tuner sees it.
                                var activePointerId: androidx.compose.ui.input.pointer.PointerId? = null
                                var dragDistance = 0f
                                var dragCurrentStationIndex = latestSelectedIndex
                                val threshold = 30.dp.toPx()
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        if (activePointerId == null) {
                                            activePointerId = event.changes.firstOrNull { it.pressed }?.id
                                            if (activePointerId != null) {
                                                dragCurrentStationIndex = latestSelectedIndex
                                                dragDistance = 0f
                                            }
                                        }
                                        val change = event.changes.firstOrNull { it.id == activePointerId }
                                        if (change == null || !change.pressed) {
                                            activePointerId = null
                                            dragDistance = 0f
                                        } else {
                                            val delta = change.positionChange().y
                                            if (delta != 0f) {
                                                dragDistance += delta
                                                while (kotlin.math.abs(dragDistance) >= threshold) {
                                                    val direction = if (dragDistance < 0f) 1 else -1
                                                    val stations = latestTunerStations
                                                    if (stations.isEmpty()) break
                                                    val current = stations.indexOfFirst {
                                                        tamilFmStations.indexOf(it) == dragCurrentStationIndex
                                                    }.coerceAtLeast(0)
                                                    val target = (current + direction).coerceIn(0, stations.lastIndex)
                                                    if (target != current) {
                                                        dragCurrentStationIndex = tamilFmStations.indexOf(stations[target])
                                                        latestChooseStation(dragCurrentStationIndex)
                                                        dragDistance -= direction * threshold
                                                    } else {
                                                        dragDistance = 0f
                                                    }
                                                }
                                                change.consume()
                                            }
                                        }
                                    }
                                }
                            },
                        verticalArrangement = Arrangement.Center
                    ) {
                        (-3..3).forEach { offset ->
                            val station = tunerStations.getOrNull(currentTunerPosition + offset)
                            if (station != null) {
                                val active = offset == 0
                                Surface(
                                    onClick = { chooseStation(tamilFmStations.indexOf(station)) },
                                    modifier = Modifier.fillMaxWidth().height(if (active) 52.dp else 36.dp)
                                        .padding(horizontal = if (active) 4.dp else 18.dp, vertical = 1.dp),
                                    shape = RoundedCornerShape(if (active) 16.dp else 10.dp),
                                    color = if (active) accent.copy(alpha = 0.20f) else Color.Transparent,
                                    border = if (active) BorderStroke(1.dp, accent.copy(alpha = 0.75f)) else null
                                ) {
                                    Row(Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Text(station.name, modifier = Modifier.weight(1f),
                                            color = if (active) PrimaryText else SecondaryText.copy(alpha = if (kotlin.math.abs(offset) == 1) 0.78f else 0.48f),
                                            fontSize = if (active) 17.sp else 13.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(station.frequency, color = if (active) accent else SecondaryText.copy(alpha = 0.55f),
                                            fontSize = if (active) 11.sp else 10.sp,
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                                    }
                                }
                            } else {
                                Spacer(Modifier.fillMaxWidth().height(if (offset == 0) 52.dp else 36.dp))
                            }
                        }
                    }
                    Text("SWIPE OR TAP TO SELECT", modifier = Modifier.fillMaxWidth(),
                        color = SecondaryText, fontSize = 10.sp, letterSpacing = 1.1.sp,
                        textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.height(if (isLandscape) 12.dp else 20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                Surface(onClick = {
                    val candidates = matchingStations.ifEmpty { tamilFmStations }
                    val current = candidates.indexOfFirst { tamilFmStations.indexOf(it) == selectedIndex }
                    chooseStation(tamilFmStations.indexOf(candidates[(current - 1 + candidates.size) % candidates.size]))
                }, modifier = Modifier.size(if (isLandscape) 48.dp else 56.dp), shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, TerminalBorder)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous station",
                            tint = PrimaryText, modifier = Modifier.size(30.dp))
                    }
                }

                Surface(onClick = {
                    val station = selected
                    if (station != null) {
                        if (radioEnabled) {
                            service?.stopRadioPlayback()
                            radioEnabled = false
                            isPlaying = false
                        } else if (station.streamUrls.isEmpty()) {
                            playbackError = "Connection unavailable for this station."
                        } else {
                            playbackError = null
                            service?.playRadioStation(station.name, station.city, station.streamUrls)
                            radioEnabled = true
                            RadioStationStore.recordRecent(context, station.key)
                        }
                    }
                }, modifier = Modifier.size(if (isLandscape) 76.dp else 108.dp), shape = CircleShape,
                    color = if (radioEnabled) red else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, if (radioEnabled) red.copy(alpha = 0.85f) else TerminalBorder)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PowerSettingsNew,
                            contentDescription = if (radioEnabled) "Turn radio off" else "Turn radio on",
                            tint = if (radioEnabled) Color.White else SecondaryText, modifier = Modifier.size(if (isLandscape) 35.dp else 46.dp))
                    }
                }

                Surface(onClick = {
                    val candidates = matchingStations.ifEmpty { tamilFmStations }
                    val current = candidates.indexOfFirst { tamilFmStations.indexOf(it) == selectedIndex }
                    chooseStation(tamilFmStations.indexOf(candidates[(current + 1) % candidates.size]))
                }, modifier = Modifier.size(if (isLandscape) 48.dp else 56.dp), shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, TerminalBorder)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next station",
                            tint = PrimaryText, modifier = Modifier.size(30.dp))
                    }
                }
            }
            Spacer(Modifier.height(if (isLandscape) 10.dp else 16.dp))
        }
    }
}
}
