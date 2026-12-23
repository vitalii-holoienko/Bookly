package io.github.vitaliiholoienko.booklytics.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Booklytics is dark-only for now (ADR-008): the cover-glow look is designed for a dark
// background, and one well-made theme beats two half-made ones. A light scheme can be
// added later without touching screens, because screens only read color *roles*.
//
// Dynamic color (Material You) is off on purpose: it would replace our amber/graphite
// palette with the user's wallpaper colors and break the designed look.
private val BooklyticsColors = darkColorScheme(
    primary = Amber,
    onPrimary = AmberInk,
    secondary = Mint,
    background = Ink,
    onBackground = Paper,
    surface = Ink,
    onSurface = Paper,
    onSurfaceVariant = Fog,
    surfaceContainerLowest = Ink,
    surfaceContainerLow = InkRaised,
    surfaceContainer = Graphite,
    surfaceContainerHigh = GraphiteHigh,
    outline = Line,
    outlineVariant = GraphiteHigh,
    error = ErrorRed,
)

@Composable
fun BooklyticsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BooklyticsColors,
        typography = Typography,
        content = content,
    )
}
