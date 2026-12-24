package io.github.vitaliiholoienko.booklytics.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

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
    ) {
        CompositionLocalProvider(
            LocalContentColor provides BooklyticsColors.onBackground,
            content = content,
        )
    }
}
