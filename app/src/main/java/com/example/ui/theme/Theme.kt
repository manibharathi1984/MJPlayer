package com.example.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAccentColor = staticCompositionLocalOf { WarmIvory }

val MJPlayerShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MJPlayerTheme(
    accentColor: Color = WarmIvory,
    glassBackground: Boolean = false,
    content: @Composable () -> Unit
) {
    // MJ Player stays in a true-black appearance. The selected accent is used only
    // for highlights and controls; it never recolors the app background or surfaces.
    val colors = darkColorScheme(
        primary = accentColor,
        onPrimary = buttonContentColorFor(accentColor),
        primaryContainer = TerminalRaisedPanel,
        onPrimaryContainer = PrimaryText,
        secondary = accentColor.copy(alpha = 0.85f),
        onSecondary = buttonContentColorFor(accentColor),
        secondaryContainer = TerminalSurfaceElevated,
        onSecondaryContainer = PrimaryText,
        tertiary = TerminalGreen,
        onTertiary = Color(0xFF000000),
        background = if (glassBackground) Color.Transparent else Color(0xFF000000),
        onBackground = PrimaryText,
        surface = if (glassBackground) Color(0xB810151D) else Color(0xFF10151D),
        onSurface = PrimaryText,
        surfaceVariant = TerminalRaisedPanel,
        onSurfaceVariant = SecondaryText,
        surfaceContainer = if (glassBackground) Color(0xC91B2430) else TerminalRaisedPanel,
        surfaceContainerHigh = if (glassBackground) Color(0xD9232E3A) else TerminalSurfaceElevated,
        surfaceContainerHighest = if (glassBackground) Color(0xE62B3745) else TerminalSurfaceHighlight,
        outline = TerminalBorder,
        outlineVariant = TerminalBorder.copy(alpha = 0.6f),
        error = Color(0xFFE05D52),
        onError = Color(0xFFFFFFFF)
    )

    CompositionLocalProvider(LocalAccentColor provides accentColor) {
        MaterialTheme(
            colorScheme = colors,
            typography = Typography,
            shapes = MJPlayerShapes
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides Typography.bodyLarge.copy(color = Color.Unspecified),
                LocalContentColor provides PrimaryText,
                content = content
            )
        }
    }
}
