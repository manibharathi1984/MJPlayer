package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import coil.compose.AsyncImage

/**
 * Shared backdrop for every app destination. The image option replaces (rather than layers on
 * top of) the default soft bubble artwork. Its URI is persisted in DataStore by SettingsManager.
 */
@Composable
fun GlassBackground(imageUri: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF100D2B), Color(0xFF17112F), Color(0xFF090A18))
                )
            )
    ) {
        if (!imageUri.isNullOrBlank()) {
            AsyncImage(
                model = imageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.34f }
            )
            Box(
                Modifier.fillMaxSize().background(Color(0x99080518))
            )
        } else {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0x665F55B8),
                    radius = size.minDimension * 0.43f,
                    center = Offset(size.width * 0.12f, size.height * 0.13f)
                )
                drawCircle(
                    color = Color(0x557F426F),
                    radius = size.minDimension * 0.34f,
                    center = Offset(size.width * 0.94f, size.height * 0.62f)
                )
                drawCircle(
                    color = Color(0x55409B91),
                    radius = size.minDimension * 0.30f,
                    center = Offset(size.width * 0.35f, size.height * 0.96f)
                )
            }
        }
    }
}
