package io.github.vitaliiholoienko.booklytics.ui.theme

import androidx.compose.ui.graphics.Color

internal val Ink = Color(0xFF0F1115)
internal val InkRaised = Color(0xFF13161C)
internal val Graphite = Color(0xFF171A21)
internal val GraphiteHigh = Color(0xFF232733)
internal val Line = Color(0xFF2A2F3A)

internal val Paper = Color(0xFFF2F0EA)
internal val Fog = Color(0xFF9AA0AB)

internal val Amber = Color(0xFFF2B654)
internal val AmberInk = Color(0xFF1A1406)
internal val Mint = Color(0xFF9FE0C0)

internal val ErrorRed = Color(0xFFFFB4AB)

internal val DefaultGlow = Color(0xFF3E6B57)

internal val CoverPalette = listOf(
    Color(0xFF2C4A3E), Color(0xFF3B1F2B), Color(0xFF1F3A52), Color(0xFF4A4A2E),
    Color(0xFF5A2E2E), Color(0xFF3E3550), Color(0xFF2E3F5A), Color(0xFF4D4430),
)

internal fun coverColorFor(id: String): Color =
    CoverPalette[Math.floorMod(id.hashCode(), CoverPalette.size)]
