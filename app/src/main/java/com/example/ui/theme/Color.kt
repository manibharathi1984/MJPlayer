package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val TerminalBlack = Color(0xFF080B14)
val GlassBase = Color(0xFF080B14)
val TerminalRaisedPanel = Color(0xFF151C2D)
val TerminalSurfaceElevated = Color(0xFF1C263B)
val TerminalSurfaceHighlight = Color(0xFF27344D)
val WarmIvory = Color(0xFFE7ECF8)
val MutedText = Color(0xFFAAB6CF)
val SubduedText = Color(0xFF7886A3)
val TerminalBorder = Color(0x557E91B8)
val PrimaryText = Color(0xFFF7F8FF)
val SecondaryText = Color(0xFFB9C4DA)
val TerminalGreen = Color(0xFF66D6B0)
val TerminalAmber = Color(0xFFFFC078)
val CelestialCyan = Color(0xFF78C8F2)
val NeonCoral = Color(0xFFFF887F)
val VioletGlow = Color(0xFFB6A0FF)
val MoonWhite = Color(0xFFFFFFFF)
val RoyalBlue = Color(0xFF648CFF)
val ElectricPurple = Color(0xFFAD83FF)
val HotPink = Color(0xFFFF79B7)
val SunsetOrange = Color(0xFFFF9568)
val LimePop = Color(0xFFB8E878)
val OceanTeal = Color(0xFF58D6CC)
val DeepRed = Color(0xFFFF6B75)
val SkyBlue = Color(0xFF67C9FF)
val Grape = Color(0xFF9D7BFF)
val Gold = Color(0xFFFFD166)

fun buttonContentColorFor(backgroundColor: Color): Color {
    val l = backgroundColor.luminance()
    val contrastWithBlack = (l + 0.05f) / 0.05f
    val contrastWithWhite = 1.05f / (l + 0.05f)
    return if (contrastWithBlack >= contrastWithWhite) Color(0xFF080B14) else Color.White
}
