package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import kotlin.math.abs
import kotlin.math.sin
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.data.model.Track
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.buttonContentColorFor
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

/**
 * Material 3 now-playing surface. The media session and all transport operations remain owned
 * by MainViewModel/PlaybackService; this composable only presents and forwards user actions.
 */
@Composable
fun AudioPlayerContent(
    viewModel: MainViewModel,
    track: Track?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isShuffle: Boolean,
    repeatMode: Int,
    lyricsOpen: Boolean,
    techText: String,
    showRemainingTime: Boolean,
    onShowSongInfo: () -> Unit,
    onOpenHome: () -> Unit
) {
    val accent = LocalAccentColor.current
    val position by viewModel.currentPositionMs.collectAsState()
    val duration by viewModel.durationMs.collectAsState()
    val total = (duration.takeIf { it > 0L } ?: track?.durationMs ?: 0L).coerceAtLeast(0L)
    var dragging by remember(track?.id) { mutableStateOf(false) }
    var dragFraction by remember(track?.id) { mutableStateOf(0f) }
    var showMenu by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        val landscape = maxWidth > maxHeight
        val panelWidth = maxWidth.coerceAtMost(560.dp)
        Box(Modifier.fillMaxSize()) {
            val themedBackground = MaterialTheme.colorScheme.background
            val playerBase = if (themedBackground.alpha < 0.01f) {
                accent.copy(alpha = 0.22f)
            } else {
                themedBackground
            }
            if (track != null && !lyricsOpen) {
                AsyncImage(
                    model = track.artModel,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                Modifier.fillMaxSize().then(
                    if (lyricsOpen) {
                        Modifier.background(playerBase)
                    } else {
                        Modifier.background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.10f),
                                0.38f to Color.Black.copy(alpha = 0.28f),
                                0.72f to accent.copy(alpha = 0.10f),
                                1f to playerBase
                            )
                        )
                    }
                )
            )
            Column(
                modifier = Modifier
                    .width(panelWidth)
                    .align(Alignment.Center)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .then(if (landscape) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(vertical = 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (landscape) Arrangement.Top else Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Now Playing",
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryText,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = onOpenHome,
                        modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = PrimaryText)
                    }
                    Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)) {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = PrimaryText)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(text = { Text("Song info") }, onClick = {
                                showMenu = false
                                onShowSongInfo()
                            })
                            DropdownMenuItem(text = { Text("Equalizer") }, onClick = {
                                showMenu = false
                                viewModel.openEqualizer()
                            })
                            DropdownMenuItem(text = { Text("Sleep timer") }, onClick = {
                                showMenu = false
                                viewModel.openSleepTimer()
                            })
                            DropdownMenuItem(text = { Text("Add to playlist") }, onClick = {
                                showMenu = false
                                track?.let(viewModel::setTrackToAddToPlaylist)
                            })
                            DropdownMenuItem(text = { Text("Browse library") }, onClick = {
                                showMenu = false
                                viewModel.navigateTo(Screen.LIBRARY)
                            })
                        }
                    }
                }

                if (track == null) {
                    Column(
                        modifier = Modifier.weight(1f, fill = false).fillMaxWidth().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Equalizer, contentDescription = null, tint = accent, modifier = Modifier.size(76.dp))
                        Spacer(Modifier.height(18.dp))
                        Text("Nothing playing", color = PrimaryText, style = MaterialTheme.typography.headlineSmall)
                        Text("Choose a song from your library to get started.", color = SecondaryText, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(18.dp))
                        Surface(onClick = { viewModel.navigateTo(Screen.LIBRARY) }, color = accent, shape = RoundedCornerShape(24.dp)) {
                            Text("Browse music", color = buttonContentColorFor(accent), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                        }
                    }
                } else {
                    // Show the actual artwork for the current song, not only its blurred backdrop.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(if (landscape) 0.65f else 1f, fill = !landscape)
                            .heightIn(min = if (landscape) 100.dp else 220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (lyricsOpen) {
                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.24f))
                            ) {
                                LyricsPanel(viewModel, Modifier.fillMaxSize())
                            }
                        } else {
                            AsyncImage(
                                model = track.artModel,
                                contentDescription = "Artwork for ${track.title}",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.Transparent,
                                            1f to Color.Black.copy(alpha = 0.78f)
                                        )
                                    )
                                    .padding(horizontal = 18.dp, vertical = 22.dp)
                            ) {
                                Text(
                                    track.title,
                                    color = accent,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    listOf(track.artist, track.album.takeIf { it.isNotBlank() && it != track.title })
                                        .filterNotNull().joinToString(" · "),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 24.dp)) {
                        val fraction = if (total > 0L) (if (dragging) dragFraction else position.toFloat() / total).coerceIn(0f, 1f) else 0f
                        val waveformTransition = rememberInfiniteTransition(label = "audio_waveform")
                        val waveformPhase by waveformTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = (2.0 * Math.PI).toFloat(),
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 1100, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "waveform_phase"
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("player_seek_slider")
                                .pointerInput(total) {
                                    detectTapGestures { tap ->
                                        val next = (tap.x / size.width).coerceIn(0f, 1f)
                                        dragFraction = next
                                        viewModel.seekTo((next * total).toLong())
                                    }
                                }
                                .pointerInput(total) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            dragging = true
                                            dragFraction = (offset.x / size.width).coerceIn(0f, 1f)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            dragFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                                        },
                                        onDragEnd = {
                                            viewModel.seekTo((dragFraction * total).toLong())
                                            dragging = false
                                        },
                                        onDragCancel = { dragging = false }
                                    )
                                }
                        ) {
                            val progress = if (dragging) dragFraction else fraction
                            val count =  72
                            val gap = 3.dp.toPx()
                            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(1.dp.toPx())
                            val centerY = size.height / 2f
                            val maxHeight = size.height * 0.88f
                            for (i in 0 until count) {
                                val normalized = i.toFloat() / (count - 1)
                                val base = 0.18f + 0.82f * abs(sin(i * 0.57f))
                                val pulse = if (isPlaying) 0.58f + 0.42f * abs(sin(i * 0.31f + waveformPhase)) else 0.72f
                                val barHeight = (maxHeight * base * pulse).coerceAtLeast(3.dp.toPx())
                                val x = i * (barWidth + gap)
                                drawRoundRect(
                                    color = if (normalized <= progress) accent else accent.copy(alpha = 0.28f),
                                    topLeft = Offset(x, centerY - barHeight / 2f),
                                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(Track.formatDuration(if (dragging) (dragFraction * total).toLong() else position), color = SecondaryText, style = MaterialTheme.typography.labelMedium)
                            Surface(color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(30.dp), border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.38f))) {
                                Text(techText.ifBlank { "Audio" }, color = accent, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                            }
                            Text(
                                if (showRemainingTime) "-${Track.formatDuration((total - position).coerceAtLeast(0L))}" else Track.formatDuration(total),
                                color = SecondaryText,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.clickable { viewModel.setShowRemainingTime(!showRemainingTime) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 12.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TransportButton(Icons.Default.SkipPrevious, "Previous", Modifier.weight(1f).height(84.dp).testTag("previous_button"), Color.White.copy(alpha = 0.13f), Color(0xFFFFEBC0)) { viewModel.skipToPrevious() }
                        TransportButton(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "Pause" else "Play", Modifier.weight(1.45f).height(84.dp).testTag("play_pause_button"), accent, buttonContentColorFor(accent), iconSize = 42.dp) { viewModel.togglePlayPause() }
                        TransportButton(Icons.Default.SkipNext, "Next", Modifier.weight(1f).height(84.dp).testTag("next_button"), Color.White.copy(alpha = 0.13f), Color(0xFFFFEBC0)) { viewModel.skipToNext() }
                    }


                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 8.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerUtilityButton(Icons.Default.Lyrics, "Lyrics", lyricsOpen, accent, "lyrics_button") {
                            if (lyricsOpen) viewModel.closeLyrics() else viewModel.openLyrics()
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                            PlayerUtilityButton(Icons.Default.Shuffle, "Shuffle", isShuffle, accent, "shuffle_button") { viewModel.toggleShuffle() }
                            val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat
                            PlayerUtilityButton(repeatIcon, "Repeat", repeatMode != Player.REPEAT_MODE_OFF, accent, "repeat_button") { viewModel.toggleRepeatMode() }
                        }
                        PlayerUtilityButton(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            "Favorite", isFavorite, accent, "favorite_button"
                        ) { track?.let { viewModel.toggleFavorite(it.id) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransportButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier,
    background: Color,
    foreground: Color,
    iconSize: androidx.compose.ui.unit.Dp = 32.dp,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(30.dp), color = background, border = androidx.compose.foundation.BorderStroke(1.dp, foreground.copy(alpha = 0.38f))) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = foreground, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
private fun PlayerUtilityButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    active: Boolean,
    accent: Color,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) accent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.055f),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (active) accent.copy(alpha = 0.55f) else TerminalBorder),
        modifier = Modifier.size(54.dp).then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = if (active) accent else SecondaryText, modifier = Modifier.size(25.dp))
        }
    }
}
