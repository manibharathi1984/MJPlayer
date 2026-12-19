package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Permanent true-black canvas with neutral smoked-glass surfaces.
val TerminalBlack = Color.Transparent
val GlassBase = Color(0xFF090C11)
val TerminalRaisedPanel = Color(0xE6131820)
val TerminalSurfaceElevated = Color(0xF01B222C)
val TerminalSurfaceHighlight = Color(0xF026303B)

// Neutral default accent; user-selected accent colours remain independent highlights.
val WarmIvory = Color(0xFFD9E0E8)
val MutedText = Color(0xFF9AA7B5)
val SubduedText = Color(0xFF687584)
val TerminalBorder = Color(0x30D9E4F2)
val PrimaryText = Color(0xFFFFFFFF)
val SecondaryText = Color(0xFFB8C3D0)

// Accent options
val TerminalGreen = Color(0xFF69B37E)
val TerminalAmber = Color(0xFFE5A855)
val CelestialCyan = Color(0xFF83AFCB)
val NeonCoral = Color(0xFFE87A65)
val VioletGlow = Color(0xFF9C91C7)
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
