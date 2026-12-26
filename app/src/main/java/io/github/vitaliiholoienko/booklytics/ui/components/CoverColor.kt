package io.github.vitaliiholoienko.booklytics.ui.components

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import coil3.Image
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun Image.dominantColor(): Color? = withContext(Dispatchers.Default) {
    val source = toBitmap()
    val bitmap = if (source.config == Bitmap.Config.HARDWARE) {
        source.copy(Bitmap.Config.ARGB_8888, false)
    } else {
        source
    } ?: return@withContext null
    val palette = Palette.from(bitmap).maximumColorCount(16).generate()
    val swatch = palette.darkVibrantSwatch ?: palette.vibrantSwatch ?: palette.dominantSwatch
    swatch?.rgb?.let { Color(it) }
}
