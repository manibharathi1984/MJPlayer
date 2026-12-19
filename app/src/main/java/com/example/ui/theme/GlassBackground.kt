package com.example.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class GlassPaletteColor(val name: String, val color: Color)

val GlassBackgroundPalette = listOf(
    GlassPaletteColor("Aurora", Color(0xFF7C83FF)),
    GlassPaletteColor("Amethyst", Color(0xFFAA83F2)),
    GlassPaletteColor("Indigo", Color(0xFF657BDB)),
    GlassPaletteColor("Sapphire", Color(0xFF4C91E8)),
    GlassPaletteColor("Arctic", Color(0xFF65B9E8)),
    GlassPaletteColor("Cyan", Color(0xFF55C9DD)),
    GlassPaletteColor("Lagoon", Color(0xFF48C5C0)),
    GlassPaletteColor("Emerald", Color(0xFF55C995)),
    GlassPaletteColor("Jade", Color(0xFF8BCB78)),
    GlassPaletteColor("Lime", Color(0xFFB8D86C)),
    GlassPaletteColor("Olive", Color(0xFFA5B36B)),
    GlassPaletteColor("Champagne", Color(0xFFE0B878)),
    GlassPaletteColor("Amber", Color(0xFFF0A65F)),
    GlassPaletteColor("Sunset", Color(0xFFE98767)),
    GlassPaletteColor("Coral", Color(0xFFF08089)),
    GlassPaletteColor("Rose", Color(0xFFE77EAD)),
    GlassPaletteColor("Blush", Color(0xFFD68AC8)),
    GlassPaletteColor("Orchid", Color(0xFFB184D9)),
    GlassPaletteColor("Ruby", Color(0xFFE36D83)),
    GlassPaletteColor("Silver", Color(0xFF9BAAC4))
)

@Composable
fun GlassBackground(color: Color, enabled: Boolean, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        if (enabled) AnimatedGlassGlow(color)
        content()
    }
}

@Composable
private fun AnimatedGlassGlow(color: Color) {
    val transition = rememberInfiniteTransition(label = "mj-v2-ambient")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mj-v2-ambient-phase"
    )
    Canvas(Modifier.fillMaxSize()) {
        drawRect(GlassBase)
        val radius = size.maxDimension * 0.78f
        val points = listOf(
            Offset(size.width * (0.12f + phase * 0.38f), size.height * (0.12f + phase * 0.20f)),
            Offset(size.width * (0.88f - phase * 0.32f), size.height * (0.78f - phase * 0.30f)),
            Offset(size.width * (0.48f + phase * 0.12f), size.height * (0.52f - phase * 0.16f))
        )
        points.forEachIndexed { index, center ->
            val alpha = if (index == 2) 0.24f else 0.38f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.32f), Color.Transparent),
                    center = center, radius = radius
                ),
                radius = radius, center = center
            )
        }
        drawRect(Brush.linearGradient(
            colors = listOf(Color(0x220D1830), Color.Transparent, Color(0x22121B38)),
            start = Offset.Zero, end = Offset(size.width, size.height)
        ))
    }
}
