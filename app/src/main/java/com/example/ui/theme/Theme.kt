package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalAccentColor = staticCompositionLocalOf { WarmIvory }

val MJPlayerShapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp),
    small = RoundedCornerShape(15.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MJPlayerTheme(
    accentColor: Color = WarmIvory,
    glassBackground: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = darkColorScheme(
        primary = accentColor,
        onPrimary = buttonContentColorFor(accentColor),
        primaryContainer = TerminalRaisedPanel,
        onPrimaryContainer = PrimaryText,
        secondary = CelestialCyan,
        onSecondary = Color(0xFF07111B),
        secondaryContainer = TerminalSurfaceElevated,
        onSecondaryContainer = PrimaryText,
        tertiary = TerminalGreen,
        onTertiary = Color(0xFF07140F),
        background = if (glassBackground) Color.Transparent else TerminalBlack,
        onBackground = PrimaryText,
        surface = if (glassBackground) Color(0xE6101727) else Color(0xFF101728),
        onSurface = PrimaryText,
        surfaceVariant = TerminalRaisedPanel,
        onSurfaceVariant = SecondaryText,
        surfaceContainer = if (glassBackground) Color(0xE8172033) else TerminalRaisedPanel,
        surfaceContainerHigh = if (glassBackground) Color(0xF01E2A42) else TerminalSurfaceElevated,
        surfaceContainerHighest = if (glassBackground) Color(0xF0273652) else TerminalSurfaceHighlight,
        outline = TerminalBorder,
        outlineVariant = TerminalBorder.copy(alpha = 0.58f),
        error = NeonCoral,
        onError = Color(0xFF210A0B)
    )
    CompositionLocalProvider(LocalAccentColor provides accentColor) {
        MaterialTheme(colorScheme = colors, typography = Typography, shapes = MJPlayerShapes) {
            CompositionLocalProvider(
                LocalTextStyle provides Typography.bodyLarge.copy(color = Color.Unspecified),
                LocalContentColor provides PrimaryText,
                content = content
            )
        }
    }
}
