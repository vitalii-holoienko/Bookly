package io.github.vitaliiholoienko.booklytics.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.ui.theme.coverColorFor

/**
 * A book cover with a built-in placeholder.
 *
 * Layering: the colored box with the title is ALWAYS drawn first. If [Book.coverUrl] exists,
 * Coil draws the image on top once it loads. So while loading, on error, or for books with
 * no cover, the user still sees a nice "printed" cover instead of a grey box.
 *
 * Width comes from [modifier]; height follows the 2:3 ratio of real book covers.
 */
@Composable
fun BookCover(
    book: Book,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    elevation: Dp = 10.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .aspectRatio(2f / 3f)
            .shadow(elevation, shape) // shadow also clips to the shape
            .background(coverColorFor(book.id))
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape),
    ) {
        Text(
            text = book.title,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(10.dp),
        )
        if (book.coverUrl != null) {
            AsyncImage(
                model = book.coverUrl,
                // Decorative: the title is already announced by the card around it.
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
            )
        }
    }
}
