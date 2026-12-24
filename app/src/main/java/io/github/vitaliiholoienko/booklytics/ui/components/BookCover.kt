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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.ui.theme.coverColorFor

@Composable
fun BookCover(
    book: Book,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    elevation: Dp = 10.dp,
    onCoverColor: ((Color) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(cornerRadius)
    var imageState by remember(book.coverUrl) {
        mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
    }
    val showTitleCover = book.coverUrl == null || imageState is AsyncImagePainter.State.Error
    val isLoading = !showTitleCover && imageState !is AsyncImagePainter.State.Success

    val colorCallback by rememberUpdatedState(onCoverColor)
    val success = imageState as? AsyncImagePainter.State.Success
    LaunchedEffect(success, showTitleCover) {
        val callback = colorCallback ?: return@LaunchedEffect
        when {
            success != null -> success.result.image.dominantColor()?.let(callback)
            showTitleCover -> callback(coverColorFor(book.id))
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(2f / 3f)
            .shadow(elevation, shape)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape),
    ) {
        when {
            showTitleCover -> TitleCover(book)
            isLoading -> Box(Modifier.fillMaxSize().shimmer())
        }
        if (book.coverUrl != null) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onState = { imageState = it },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
            )
        }
    }
}

@Composable
private fun TitleCover(book: Book) {
    Box(
        Modifier
            .fillMaxSize()
            .background(coverColorFor(book.id)),
    ) {
        Text(
            text = book.title,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(10.dp),
        )
    }
}
