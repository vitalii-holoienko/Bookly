package io.github.vitaliiholoienko.booklytics.ui.theme

import androidx.compose.ui.graphics.Color

// Design tokens from the "1A · Cover glow" mockup.
// Raw colors live here; screens never use them directly — they read
// MaterialTheme.colorScheme roles (see Theme.kt), so a palette change is one edit.

internal val Ink = Color(0xFF0F1115)          // app background
internal val InkRaised = Color(0xFF13161C)    // bars
internal val Graphite = Color(0xFF171A21)     // cards
internal val GraphiteHigh = Color(0xFF232733) // card borders, pressed states
internal val Line = Color(0xFF2A2F3A)         // dividers, progress track

internal val Paper = Color(0xFFF2F0EA)        // primary text
internal val Fog = Color(0xFF9AA0AB)          // secondary text (passes 4.5:1 on Ink)

internal val Amber = Color(0xFFF2B654)        // accent: active tab, scanner, progress
internal val AmberInk = Color(0xFF1A1406)     // text/icons on Amber
internal val Mint = Color(0xFF9FE0C0)         // small labels on the glow

internal val ErrorRed = Color(0xFFFFB4AB)

/** Default glow behind "Continue reading" until we extract it from the cover (Palette, later step). */
internal val DefaultGlow = Color(0xFF3E6B57)

/**
 * Placeholder cover colors. A book without a cover image gets one of these,
 * picked from its id, so the same book always has the same color.
 */
internal val CoverPalette = listOf(
    Color(0xFF2C4A3E), Color(0xFF3B1F2B), Color(0xFF1F3A52), Color(0xFF4A4A2E),
    Color(0xFF5A2E2E), Color(0xFF3E3550), Color(0xFF2E3F5A), Color(0xFF4D4430),
)

/** Stable placeholder color for a book id. floorMod, not %, because hashCode() can be negative. */
internal fun coverColorFor(id: String): Color =
    CoverPalette[Math.floorMod(id.hashCode(), CoverPalette.size)]
