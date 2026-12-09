package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Glass theme. The app draws a coloured glow (GlassBackground) behind everything, so screens stay
// transparent and cards are frosted-glass panels. Dialogs and sheets are near-opaque tinted glass
// so their text stays readable. Video keeps its own pure black (see VideoPlayerSurface).
val TerminalBlack = Color(0x00000000)
val TerminalRaisedPanel = Color(0x26FFFFFF)
val TerminalSurfaceElevated = Color(0xF2221B44)
val TerminalSurfaceHighlight = Color(0x3DFFFFFF)
val GlassBase = Color(0xFF0B0820)
val GlassPopup = Color(0xF2221B44)

// Neutral default accent; user-selected accent colours remain independent highlights.
val WarmIvory = Color(0xFFE6E6EB)
val MutedText = Color(0xFFA6A6AE)
val SubduedText = Color(0xFF777780)
val TerminalBorder = Color(0x47FFFFFF)
val PrimaryText = Color(0xFFFFFFFF)
val SecondaryText = Color(0xFFD0D0D6)

// Accent options
val TerminalGreen = Color(0xFF69B37E)
val TerminalAmber = Color(0xFFE5A855)
val CelestialCyan = Color(0xFF70C4E8)
val NeonCoral = Color(0xFFE87A65)
val VioletGlow = Color(0xFFB88EE8)
val MoonWhite = Color(0xFFFFFFFF)
val RoyalBlue = Color(0xFF4169E1)
val ElectricPurple = Color(0xFF9B5DE5)
val HotPink = Color(0xFFFF4FA3)
val SunsetOrange = Color(0xFFFF7A45)
val LimePop = Color(0xFFB7E445)
val OceanTeal = Color(0xFF19C7B8)
val DeepRed = Color(0xFFE53935)
val SkyBlue = Color(0xFF38BDF8)
val Grape = Color(0xFF7C3AED)
val Gold = Color(0xFFFFC107)

/**
 * Black or white, whichever contrasts more with [backgroundColor] (WCAG contrast ratio).
 */
fun buttonContentColorFor(backgroundColor: Color): Color {
    val l = backgroundColor.luminance()
    val contrastWithBlack = (l + 0.05f) / 0.05f
    val contrastWithWhite = 1.05f / (l + 0.05f)
    return if (contrastWithBlack >= contrastWithWhite) Color(0xFF000000) else Color(0xFFFFFFFF)
}
