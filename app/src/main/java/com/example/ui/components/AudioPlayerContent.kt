package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.data.model.Track
import com.example.service.PlaybackService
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
    var dragFraction by remember(track?.id) { mutableFloatStateOf(0f) }
    var showMenu by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(PlaybackService.instance?.player?.volume ?: 1f) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Color(0xFF211D16))
    ) {
        val landscape = maxWidth > maxHeight
        val panelWidth = maxWidth.coerceAtMost(560.dp)
        Box(Modifier.fillMaxSize()) {
            if (track != null) {
                AsyncImage(
                    model = track.artModel,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().blur(34.dp)
                )
            }
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color(0xAA17150F),
                        0.34f to Color(0xB51C1912),
                        0.62f to Color(0xF21D1911),
                        1f to Color(0xFF17130D)
                    )
                )
            )
            Column(
                modifier = Modifier
                    .width(panelWidth)
                    .align(Alignment.Center)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .then(if (landscape) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(horizontal = if (landscape) 22.dp else 28.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (landscape) Arrangement.Top else Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onOpenHome) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Close player", tint = PrimaryText)
                    }
                    Text(
                        "Now Playing",
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryText,
                        fontWeight = FontWeight.Bold
                    )
                    Box {
                        IconButton(onClick = { viewModel.navigateTo(Screen.QUEUE) }) {
                            Icon(Icons.Default.QueueMusic, contentDescription = "Queue", tint = PrimaryText)
                        }
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 34.dp).size(34.dp)
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = PrimaryText)
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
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
                    // Artwork is the softly blurred full-screen canvas, matching the supplied reference.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(if (landscape) 0.65f else 1f, fill = false)
                            .heightIn(min = if (landscape) 90.dp else 160.dp, max = if (landscape) 150.dp else 430.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Crossfade(targetState = lyricsOpen, animationSpec = tween(220), label = "player-art-lyrics") { showLyrics ->
                            if (showLyrics) {
                                LyricsPanel(viewModel, Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp)).background(Color.Black.copy(alpha = 0.26f)))
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(track.album.takeIf { it.isNotBlank() } ?: "MJ PLAYER", color = Color.White.copy(alpha = 0.84f), style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(12.dp))
                                    Text(track.title, color = Color.White, style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Medium, lineHeight = 54.sp), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(track.title, color = PrimaryText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                listOf(track.artist, track.album.takeIf { it.isNotBlank() && it != track.title }).filterNotNull().joinToString(" · "),
                                color = SecondaryText,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { viewModel.toggleFavorite(track.id) }) {
                            Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = if (isFavorite) "Remove favourite" else "Add favourite", tint = if (isFavorite) accent else SecondaryText, modifier = Modifier.size(27.dp))
                        }
                    }

                    Column(Modifier.fillMaxWidth()) {
                        val fraction = if (total > 0L) (if (dragging) dragFraction else position.toFloat() / total).coerceIn(0f, 1f) else 0f
                        Slider(
                            value = fraction,
                            onValueChange = { dragging = true; dragFraction = it },
                            onValueChangeFinished = {
                                viewModel.seekTo((dragFraction * total).toLong())
                                dragging = false
                            },
                            modifier = Modifier.fillMaxWidth().height(32.dp).testTag("player_seek_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = accent.copy(alpha = 0.28f)
                            )
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(Track.formatDuration(if (dragging) (dragFraction * total).toLong() else position), color = SecondaryText, style = MaterialTheme.typography.labelMedium)
                            Surface(color = Color.White.copy(alpha = 0.09f), shape = RoundedCornerShape(30.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))) {
                                Text(techText.ifBlank { "Audio" }, color = Color(0xFFF0D58B), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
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
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TransportButton(Icons.Default.SkipPrevious, "Previous", Modifier.weight(1f).height(84.dp).testTag("previous_button"), Color.White.copy(alpha = 0.13f), Color(0xFFFFEBC0)) { viewModel.skipToPrevious() }
                        TransportButton(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "Pause" else "Play", Modifier.weight(1.45f).height(84.dp).testTag("play_pause_button"), accent, buttonContentColorFor(accent), iconSize = 42.dp) { viewModel.togglePlayPause() }
                        TransportButton(Icons.Default.SkipNext, "Next", Modifier.weight(1f).height(84.dp).testTag("next_button"), Color.White.copy(alpha = 0.13f), Color(0xFFFFEBC0)) { viewModel.skipToNext() }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.VolumeDown, contentDescription = "Volume down", tint = SecondaryText, modifier = Modifier.size(22.dp))
                        Slider(
                            value = volume.coerceIn(0f, 1f),
                            onValueChange = {
                                volume = it
                                PlaybackService.instance?.player?.volume = it
                            },
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = accent.copy(alpha = 0.25f))
                        )
                        Icon(Icons.Default.VolumeUp, contentDescription = "Volume up", tint = SecondaryText, modifier = Modifier.size(22.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerUtilityButton(Icons.Default.Lyrics, "Lyrics", lyricsOpen, accent, "lyrics_button") {
                            if (lyricsOpen) viewModel.closeLyrics() else viewModel.openLyrics()
                        }
                        PlayerUtilityButton(Icons.Default.Shuffle, "Shuffle", isShuffle, accent, "shuffle_button") { viewModel.toggleShuffle() }
                        val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat
                        PlayerUtilityButton(repeatIcon, "Repeat", repeatMode != Player.REPEAT_MODE_OFF, accent, "repeat_button") { viewModel.toggleRepeatMode() }
                        PlayerUtilityButton(Icons.Default.Equalizer, "Equalizer", false, accent) { viewModel.openEqualizer() }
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
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(30.dp), color = background) {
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
        shape = CircleShape,
        color = if (active) accent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.055f),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (active) accent.copy(alpha = 0.55f) else TerminalBorder),
        modifier = Modifier.size(62.dp).then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = if (active) accent else SecondaryText, modifier = Modifier.size(25.dp))
        }
    }
}
