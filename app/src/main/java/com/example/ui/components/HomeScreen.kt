package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.data.model.Track
import com.example.ui.theme.LocalAccentColor
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

@Composable
fun HomeScreen(viewModel: MainViewModel, onRadioSelected: (RadioStation) -> Unit = {}) {
    val tracks by viewModel.allTracks.collectAsState()
    val history by viewModel.playHistory.collectAsState()
    val radioRecentKeys by RadioStationStore.recents.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(Unit) { RadioStationStore.load(context) }
    val scheme = MaterialTheme.colorScheme
    val antique = LocalAccentColor.current
    val glass = scheme.surfaceVariant.copy(alpha = 0.72f)
    val border = Color.White.copy(alpha = 0.12f)
    val audioCount = tracks.count { !it.isVideo }
    val videos = tracks.filter { it.isVideo }.sortedByDescending { it.dateAdded }
    val newestAudio = tracks.filter { !it.isVideo }.sortedByDescending { it.dateAdded }.take(8)
    val recentHistory = history.distinctBy { it.trackId }.take(8)
    val recentRadio = radioRecentKeys.mapNotNull { key -> tamilFmStations.firstOrNull { it.key == key } }.take(6)

    Box(Modifier.fillMaxSize().background(scheme.background)) {
        Box(Modifier.align(Alignment.TopEnd).padding(top = 30.dp, end = 8.dp)
            .size(190.dp).blur(58.dp).background(Color.White.copy(alpha = 0.025f), CircleShape))
        Box(Modifier.align(Alignment.BottomStart).padding(bottom = 90.dp, start = 4.dp)
            .size(170.dp).blur(56.dp).background(Color.White.copy(alpha = 0.018f), CircleShape))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(19.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("MJ Player", color = antique, fontSize = 35.sp,
                            lineHeight = 40.sp, fontWeight = FontWeight.Bold)
                        Text("YOUR MEDIA LIBRARY", color = scheme.onSurface.copy(alpha = 0.52f),
                            fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = { viewModel.navigateTo(Screen.SEARCH) }) {
                        Icon(Icons.Default.Search, contentDescription = "Search audio, video and radio", tint = antique)
                    }
                    IconButton(onClick = { viewModel.navigateTo(Screen.SETTINGS) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = antique)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp), modifier = Modifier.fillMaxWidth()) {
                    LibraryTile("Audio", "$audioCount tracks", Icons.Default.LibraryMusic, antique, glass, border,
                        Modifier.weight(1f)) { viewModel.navigateTo(Screen.AUDIO) }
                    LibraryTile("Video", "${videos.size} videos", Icons.Default.Movie, antique, glass, border,
                        Modifier.weight(1f)) { viewModel.navigateTo(Screen.VIDEO) }
                }
            }

            item { HomeSectionTitle("QUICK ACCESS", antique) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShortcutRow("Recently Played", Icons.Default.History, antique, glass, border, Modifier.weight(1f)) {
                            viewModel.navigateTo(Screen.HISTORY)
                        }
                        ShortcutRow("Playlist", Icons.Default.PlaylistPlay, antique, glass, border, Modifier.weight(1f)) {
                            viewModel.navigateTo(Screen.PLAYLISTS)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShortcutRow("Favorites", Icons.Default.Favorite, antique, glass, border, Modifier.weight(1f)) {
                            viewModel.navigateTo(Screen.FAVORITES)
                        }
                        ShortcutRow("Statistics", Icons.Default.BarChart, antique, glass, border, Modifier.weight(1f)) {
                            viewModel.navigateTo(Screen.STATS)
                        }
                    }
                }
            }

            item {
                val lastAudio = history.firstNotNullOfOrNull { entry ->
                    tracks.firstOrNull { it.id == entry.trackId && !it.isVideo }
                } ?: newestAudio.firstOrNull()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("RECENTLY ADDED AUDIO", color = scheme.onSurface.copy(alpha = 0.78f),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.35.sp,
                        modifier = Modifier.weight(1f))
                    if (lastAudio != null) {
                        Row(Modifier.clip(RoundedCornerShape(20.dp))
                            .background(antique.copy(alpha = 0.14f))
                            .border(1.dp, antique.copy(alpha = 0.34f), RoundedCornerShape(20.dp))
                            .clickable {
                                viewModel.playTrack(lastAudio)
                                viewModel.navigateTo(Screen.PLAYER)
                            }.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Resume audio",
                                tint = antique, modifier = Modifier.size(17.dp))
                            Text("Resume", color = antique, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                    Text("Open audio", color = antique, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                            viewModel.navigateTo(Screen.AUDIO)
                        }.padding(6.dp))
                }
            }
            if (newestAudio.isEmpty()) {
                item { EmptyHomePanel("No audio tracks found in your library", glass, border) }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(newestAudio, key = { it.id }) { track ->
                            RecentAudioCard(track, antique, glass, border) {
                                viewModel.playTrack(track)
                                viewModel.navigateTo(Screen.PLAYER)
                            }
                        }
                    }
                }
            }
            item {
                val lastVideo = history.firstNotNullOfOrNull { entry ->
                    tracks.firstOrNull { it.id == entry.trackId && it.isVideo }
                } ?: videos.firstOrNull()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("RECENTLY ADDED VIDEO", color = scheme.onSurface.copy(alpha = 0.78f),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.35.sp,
                        modifier = Modifier.weight(1f))
                    if (lastVideo != null) {
                        Row(Modifier.clip(RoundedCornerShape(20.dp))
                            .background(antique.copy(alpha = 0.14f))
                            .border(1.dp, antique.copy(alpha = 0.34f), RoundedCornerShape(20.dp))
                            .clickable {
                                viewModel.playTrack(lastVideo)
                                viewModel.navigateTo(Screen.PLAYER)
                            }.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Resume video",
                                tint = antique, modifier = Modifier.size(17.dp))
                            Text("Resume", color = antique, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                    Text("See all", color = antique, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                            viewModel.navigateTo(Screen.VIDEO)
                        }.padding(6.dp))
                }
            }
            if (videos.isEmpty()) {
                item { EmptyHomePanel("No videos found in your library", glass, border) }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(videos.take(10), key = { it.id }) { track ->
                            RecentVideoCard(track, antique, glass, border) {
                                viewModel.playTrack(track)
                                viewModel.navigateTo(Screen.PLAYER)
                            }
                        }
                    }
                }
            }

            item { HomeSectionTitle("RADIO RECENT", antique, "Open Radio") { viewModel.navigateTo(Screen.RADIO) } }
            if (recentRadio.isEmpty()) {
                item { EmptyHomePanel("Recently listened FM stations will appear here", glass, border) }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentRadio.forEach { station ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(glass)
                                .border(1.dp, border, RoundedCornerShape(16.dp)).clickable { onRadioSelected(station) }
                                .padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(43.dp).clip(RoundedCornerShape(11.dp)).background(antique.copy(alpha = 0.13f)),
                                    contentAlignment = Alignment.Center) { Icon(Icons.Default.Radio, contentDescription = null, tint = antique) }
                                Column(Modifier.weight(1f).padding(start = 11.dp)) {
                                    Text(station.name, color = scheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(station.city + " · " + station.frequency, color = scheme.onSurface.copy(alpha = 0.55f), fontSize = 10.sp)
                                }
                                Text("›", color = antique, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }

            item {
                HomeSectionTitle("RECENT HISTORY", antique, "View history") {
                    viewModel.navigateTo(Screen.HISTORY)
                }
            }
            if (recentHistory.isEmpty()) {
                item { EmptyHomePanel("Your played media will appear here", glass, border) }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentHistory.take(5).forEach { item ->
                            HistoryRow(item.title, item.artist, item.albumArtUri, antique, glass, border) {
                                viewModel.navigateTo(Screen.HISTORY)
                            }
                        }
                    }
                }
            }

        }
    }
}

@Composable
private fun HomeSectionTitle(title: String, accent: Color, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
            fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.35.sp,
            modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(action, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(6.dp))
        }
    }
}

@Composable
private fun LibraryTile(
    title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color, glass: Color, border: Color, modifier: Modifier, onClick: () -> Unit
) {
    Card(modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = glass), border = BorderStroke(1.dp, border)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ShortcutRow(
    title: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color, glass: Color, border: Color, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = glass),
        border = BorderStroke(1.dp, border)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            Text("›", color = accent, fontSize = 23.sp)
        }
    }
}

@Composable
private fun TrackArtwork(track: Track, modifier: Modifier, contentScale: ContentScale) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, track.contentUri, track.albumArtUri) {
        value = withContext(Dispatchers.IO) {
            var result: Bitmap? = null
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, Uri.parse(track.contentUri))
                if (track.isVideo) {
                    result = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } else {
                    val bytes = retriever.embeddedPicture
                    if (bytes != null) result = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
            } catch (_: Exception) {
            } finally {
                runCatching { retriever.release() }
            }
            if (result == null && !track.albumArtUri.isNullOrBlank()) {
                result = runCatching {
                    context.contentResolver.openInputStream(Uri.parse(track.albumArtUri))?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }.getOrNull()
            }
            result
        }
    }
    if (bitmap != null) {
        androidx.compose.foundation.Image(bitmap = bitmap!!.asImageBitmap(),
            contentDescription = null, contentScale = contentScale, modifier = modifier)
    }
}

@Composable
private fun RecentVideoCard(track: Track, accent: Color, glass: Color, border: Color, onClick: () -> Unit) {
    Column(Modifier.width(176.dp).clip(RoundedCornerShape(19.dp)).background(glass)
        .border(1.dp, border, RoundedCornerShape(19.dp)).clickable(onClick = onClick).padding(8.dp)) {
        Box(Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.12f))) {
            TrackArtwork(track, Modifier.fillMaxSize(), ContentScale.Crop)
            Box(Modifier.align(Alignment.Center).size(34.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
            }
        }
        Text(track.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp, start = 3.dp, end = 3.dp))
        Text(track.formattedDuration, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.54f),
            fontSize = 10.sp, modifier = Modifier.padding(start = 3.dp, bottom = 3.dp))
    }
}

@Composable
private fun RecentAudioCard(track: Track, accent: Color, glass: Color, border: Color, onClick: () -> Unit) {
    Column(Modifier.width(116.dp).clip(RoundedCornerShape(18.dp)).background(glass)
        .border(1.dp, border, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(8.dp)) {
        Box(Modifier.size(100.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center) {
            TrackArtwork(track, Modifier.fillMaxSize(), ContentScale.Crop)
        }
        Text(track.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 7.dp, start = 2.dp, end = 2.dp))
        Text(track.artist, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.52f), fontSize = 9.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 2.dp, bottom = 3.dp))
    }
}

@Composable
private fun HistoryRow(
    title: String, artist: String, artUri: String?, accent: Color, glass: Color, border: Color, onClick: () -> Unit
) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(glass)
        .border(1.dp, border, RoundedCornerShape(16.dp)).clickable(onClick = onClick)
        .padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(43.dp).clip(RoundedCornerShape(11.dp)).background(accent.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center) {
            AsyncImage(model = artUri, contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize())
            if (artUri == null) Icon(Icons.Default.History, contentDescription = null, tint = accent)
        }
        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f), fontSize = 10.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("›", color = accent, fontSize = 22.sp)
    }
}

@Composable
private fun EmptyHomePanel(message: String, glass: Color, border: Color) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = glass),
        border = BorderStroke(1.dp, border)) {
        Text(message, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(18.dp))
    }
}
