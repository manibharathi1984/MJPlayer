package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Full-screen frosted-glass backdrop used by the optional Glass Background theme. */
@Composable
fun GlassBackground(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(GlassBase)
            val radius = maxOf(size.minDimension * 0.95f, size.maxDimension * 0.5f)
            val glows = listOf(
                Triple(Offset(size.width * 0.10f, size.height * 0.10f), radius, Color(0xFF7F77DD)),
                Triple(Offset(size.width, size.height * 0.52f), radius * 0.95f, Color(0xFFD4537E)),
                Triple(Offset(size.width * 0.15f, size.height * 0.95f), radius, Color(0xFF1D9E75))
            )
            glows.forEach { (center, r, color) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.48f), color.copy(alpha = 0f)),
                        center = center,
                        radius = r
                    ),
                    radius = r,
                    center = center
                )
            }
        }
        content()
    }
}
