package com.example.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAccentColor = staticCompositionLocalOf { WarmIvory }

@Composable
fun MJPlayerTheme(
    accentColor: Color = WarmIvory,
    content: @Composable () -> Unit
) {
    // Glass appearance: transparent screens over GlassBackground, frosted panels. The selected
    // accent is used only for highlights and controls.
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
        background = TerminalBlack,
        onBackground = PrimaryText,
        surface = Color(0x1AFFFFFF),
        onSurface = PrimaryText,
        surfaceVariant = TerminalRaisedPanel,
        onSurfaceVariant = SecondaryText,
        surfaceContainerLow = GlassPopup,
        surfaceContainer = GlassPopup,
        surfaceContainerHigh = GlassPopup,
        surfaceContainerHighest = GlassPopup,
        outline = TerminalBorder,
        outlineVariant = TerminalBorder.copy(alpha = 0.6f),
        error = Color(0xFFE05D52),
        onError = Color(0xFFFFFFFF)
    )

    CompositionLocalProvider(LocalAccentColor provides accentColor) {
        MaterialTheme(
            colorScheme = colors,
            typography = Typography
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides Typography.bodyLarge.copy(color = Color.Unspecified),
                LocalContentColor provides PrimaryText,
                content = content
            )
        }
    }
}
