package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.data.model.Track
import com.example.ui.theme.LocalAccentColor
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

/** Compact floating now-playing dock shared by audio and video screens. */
@Composable
fun MiniPlayerBar(viewModel: MainViewModel, track: Track, modifier: Modifier = Modifier) {
    val isPlaying by viewModel.isPlaying.collectAsState()
    val position by viewModel.currentPositionMs.collectAsState()
    val duration by viewModel.durationMs.collectAsState()
    val accent = LocalAccentColor.current
    val progress = if (duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f

    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(21.dp)).clickable { viewModel.navigateTo(Screen.PLAYER) },
        shape = RoundedCornerShape(21.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.36f)),
        shadowElevation = 8.dp
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(
                        accent.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                        accent.copy(alpha = 0.08f)
                    )))
                    .padding(start = 10.dp, end = 7.dp, top = 8.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(49.dp).clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (track.isVideo) Icons.Default.Movie else Icons.Default.MusicNote,
                        contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                    AsyncImage(model = track.artModel, contentDescription = null,
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Column(Modifier.weight(1f).padding(start = 11.dp, end = 5.dp)) {
                    Text(track.title, color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (track.isVideo) "VIDEO" else "NOW PLAYING",
                            color = accent, style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold)
                        Text("  ·  ", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                        Text(track.artist, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f),
                            style = MaterialTheme.typography.labelSmall, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
                IconButton(onClick = { viewModel.togglePlayPause() }, modifier = Modifier.size(43.dp)) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = accent, modifier = Modifier.size(29.dp))
                }
                IconButton(onClick = { viewModel.skipToNext() }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp))
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                drawStopIndicator = {},
                modifier = Modifier.fillMaxWidth().height(3.dp)
            )
        }
    }
}
