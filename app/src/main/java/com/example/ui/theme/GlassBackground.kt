package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** A named set of three glow colours for the glass background. */
data class GlassPreset(val name: String, val bubbles: List<Color>)

val GlassPresets = listOf(
    GlassPreset("Aurora", listOf(Color(0xFF7F77DD), Color(0xFFD4537E), Color(0xFF1D9E75))),
    GlassPreset("Sunset", listOf(Color(0xFFFF7A45), Color(0xFFFF4FA3), Color(0xFFFFC107))),
    GlassPreset("Ocean", listOf(Color(0xFF38BDF8), Color(0xFF19C7B8), Color(0xFF4169E1))),
    GlassPreset("Forest", listOf(Color(0xFF69B37E), Color(0xFFB7E445), Color(0xFF19C7B8))),
    GlassPreset("Berry", listOf(Color(0xFF9B5DE5), Color(0xFFFF4FA3), Color(0xFF7C3AED))),
    GlassPreset("Mono", listOf(Color(0xFF8E8EA0), Color(0xFF5E5E70), Color(0xFFB4B4C4)))
)

/** Colours the user can pick for a single bubble. */
val GlassSwatches = listOf(
    Color(0xFF7F77DD), Color(0xFF9B5DE5), Color(0xFF7C3AED), Color(0xFFD4537E),
    Color(0xFFFF4FA3), Color(0xFFE53935), Color(0xFFFF7A45), Color(0xFFFFC107),
    Color(0xFFB7E445), Color(0xFF69B37E), Color(0xFF1D9E75), Color(0xFF19C7B8),
    Color(0xFF38BDF8), Color(0xFF4169E1), Color(0xFF8E8EA0), Color(0xFFFFFFFF)
)

private val DefaultBubbles = GlassPresets.first().bubbles

/** "RRGGBB,RRGGBB,RRGGBB" to three colours; anything unreadable falls back to the default set. */
fun parseGlassBubbles(value: String): List<Color> {
    val parsed = value.split(',').mapNotNull { part ->
        part.trim().takeIf { it.length == 6 }?.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
    }
    return if (parsed.size == 3) parsed else DefaultBubbles
}

fun formatGlassBubbles(colors: List<Color>): String =
    colors.take(3).joinToString(",") { c ->
        "%06X".format(
            (Math.round(c.red * 255f) shl 16) or (Math.round(c.green * 255f) shl 8) or Math.round(c.blue * 255f)
        )
    }

/**
 * The glass theme's backdrop: a deep tinted base with three soft glowing bubbles. Screens and cards
 * are transparent or translucent, so the bubbles show through them as frosted glass.
 * [intensity] is 20..100.
 */
@Composable
fun GlassBackground(
    bubbles: List<Color>,
    bubblesOn: Boolean,
    intensity: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val base = remember(bubbles) { lerp(GlassBase, bubbles.first(), 0.10f).copy(alpha = 1f) }
    val strength = (intensity.coerceIn(20, 100) / 100f) * 0.75f
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(base)
            if (bubblesOn) {
                val w = size.width
                val h = size.height
                // Sized from both sides, so the glow looks the same upright and sideways.
                val r = maxOf(minOf(w, h) * 0.95f, maxOf(w, h) * 0.5f)
                val spots = listOf(
                    Triple(Offset(w * 0.10f, h * 0.10f), r, bubbles[0]),
                    Triple(Offset(w * 1.00f, h * 0.52f), r * 0.95f, bubbles[1]),
                    Triple(Offset(w * 0.15f, h * 0.95f), r, bubbles[2])
                )
                spots.forEach { (center, radius, color) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(color.copy(alpha = strength), color.copy(alpha = 0f)),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }
        }
        content()
    }
}
