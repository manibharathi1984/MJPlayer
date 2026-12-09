package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class GlassPaletteColor(val name: String, val color: Color)

/** Twenty selectable colourways for the optional glass background. */
val GlassBackgroundPalette = listOf(
    GlassPaletteColor("Amethyst", Color(0xFF8B5CF6)),
    GlassPaletteColor("Violet", Color(0xFF6D4AFF)),
    GlassPaletteColor("Royal Blue", Color(0xFF4169E1)),
    GlassPaletteColor("Ocean", Color(0xFF1677C8)),
    GlassPaletteColor("Ice Blue", Color(0xFF56B4E9)),
    GlassPaletteColor("Cyan", Color(0xFF00B8D9)),
    GlassPaletteColor("Teal", Color(0xFF0F9D8A)),
    GlassPaletteColor("Emerald", Color(0xFF16A36A)),
    GlassPaletteColor("Mint", Color(0xFF55B89A)),
    GlassPaletteColor("Lime", Color(0xFF84B547)),
    GlassPaletteColor("Olive", Color(0xFF8B8D35)),
    GlassPaletteColor("Gold", Color(0xFFD6A52A)),
    GlassPaletteColor("Amber", Color(0xFFE58A24)),
    GlassPaletteColor("Sunset", Color(0xFFE36B45)),
    GlassPaletteColor("Coral", Color(0xFFE76F75)),
    GlassPaletteColor("Rose", Color(0xFFD95786)),
    GlassPaletteColor("Pink", Color(0xFFE65AA8)),
    GlassPaletteColor("Magenta", Color(0xFFC044B5)),
    GlassPaletteColor("Crimson", Color(0xFFC43D55)),
    GlassPaletteColor("Silver", Color(0xFF9AA7B5))
)

/** Full-screen frosted-glass backdrop used by the optional Glass Background theme. */
@Composable
fun GlassBackground(
    color: Color,
    enabled: Boolean,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (enabled) {
                drawRect(GlassBase)
                val radius = maxOf(size.minDimension * 0.95f, size.maxDimension * 0.5f)
                val glows = listOf(
                    Triple(Offset(size.width * 0.10f, size.height * 0.10f), radius, color),
                    Triple(Offset(size.width, size.height * 0.52f), radius * 0.95f, color),
                    Triple(Offset(size.width * 0.15f, size.height * 0.95f), radius, color)
                )
                glows.forEach { (center, r, glowColor) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.50f), glowColor.copy(alpha = 0f)),
                            center = center,
                            radius = r
                        ),
                        radius = r,
                        center = center
                    )
                }
            }
        }
        content()
    }
}
