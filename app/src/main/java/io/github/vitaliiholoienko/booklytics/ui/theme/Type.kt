package io.github.vitaliiholoienko.booklytics.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.vitaliiholoienko.booklytics.R

// Both fonts are VARIABLE fonts: one .ttf contains every weight (a "wght" axis from 100 to 900).
// Font(resId, weight) sets that axis automatically on API 26+, which is exactly our minSdk.
// So two files (≈1.2 MB) replace the ~10 static files we would otherwise ship.
// Licence: SIL Open Font License — free to bundle; texts in docs/licenses/.

/** Serif with character, for book titles — the "bookish" voice of the app. */
private val Fraunces = FontFamily(
    Font(R.font.fraunces, FontWeight.Medium),
    Font(R.font.fraunces, FontWeight.SemiBold),
)

/** Neutral sans for everything else: UI, labels, numbers. */
private val Inter = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
)

val Typography = Typography(
    // Book title on the "Continue reading" card
    headlineSmall = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp, lineHeight = 28.sp,
    ),
    // Section headers and empty-state titles
    titleLarge = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Bold,
        fontSize = 19.sp, lineHeight = 24.sp, letterSpacing = (-0.01).em,
    ),
    // Title text printed on a placeholder cover
    titleSmall = TextStyle(
        fontFamily = Fraunces, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 16.sp,
    ),
    bodyLarge = TextStyle(fontFamily = Inter, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = Inter, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    // "CONTINUE" overline
    labelMedium = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, letterSpacing = 0.08.em,
    ),
    // Bottom bar labels
    labelSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 11.sp),
)
