package io.github.vitaliiholoienko.booklytics.feature.details

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesInfo
import io.github.vitaliiholoienko.booklytics.ui.components.BookCover
import io.github.vitaliiholoienko.booklytics.ui.components.shimmer
import io.github.vitaliiholoienko.booklytics.ui.icon
import io.github.vitaliiholoienko.booklytics.ui.labelRes
import io.github.vitaliiholoienko.booklytics.ui.theme.BooklyticsTheme
import io.github.vitaliiholoienko.booklytics.ui.theme.DefaultGlow
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.Locale
import java.time.ZoneId
import java.time.Instant
import io.github.vitaliiholoienko.booklytics.domain.model.FinishDate

@Composable
fun BookDetailsScreen(
    bookId: String,
    onBack: () -> Unit,
    onBookClick: (Book) -> Unit,
    viewModel: BookDetailsViewModel = koinViewModel(key = bookId) { parametersOf(bookId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BookDetailsContent(
        state = state,
        onBack = onBack,
        onBookClick = onBookClick,
        onRetry = viewModel::onRetry,
        onStatusSelected = viewModel::onStatusSelected,
        onRemove = viewModel::onRemoveFromLibrary,
    )
}

@Composable
fun BookDetailsContent(
    state: BookDetailsUiState,
    onBack: () -> Unit,
    onBookClick: (Book) -> Unit,
    onRetry: () -> Unit,
    onStatusSelected: (ReadingStatus, Int?, Int?, FinishDate) -> Unit,
    onRemove: () -> Unit,
) {
    var glow by remember { mutableStateOf(DefaultGlow) }
    val animatedGlow by animateColorAsState(glow, tween(600), label = "glow")
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val book = state.book

    Box(Modifier.fillMaxSize()) {
        when {
            book == null && state.isError -> DetailsError(onRetry)
            book == null -> DetailsSkeleton()
            else -> LazyColumn(
                contentPadding = PaddingValues(
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 32.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                item(key = "header") {
                    Header(
                        book = book,
                        details = state.details,
                        entry = state.entry,
                        glow = animatedGlow,
                        onCoverColor = { color -> glow = lerp(color, Color.White, 0.08f) },
                        onStatusClick = { showSheet = true },
                    )
                }
                state.details?.subjects?.takeIf { it.isNotEmpty() }?.let { subjects ->
                    item(key = "subjects") { SubjectChips(subjects.take(5)) }
                }
                item(key = "about") {
                    About(description = state.details?.description, isLoading = state.isLoading)
                }
                if (state.series.isNotEmpty()) {
                    item(key = "series") {
                        SeriesRow(
                            name = state.details?.series?.name.orEmpty(),
                            books = state.series,
                            currentId = book.id,
                            position = state.seriesPosition,
                            onBookClick = onBookClick,
                        )
                    }
                }
                if (state.similar.isNotEmpty()) {
                    item(key = "similar") { SimilarRow(state.similar, onBookClick) }
                }
            }
        }
        FilledTonalIconButton(
            onClick = onBack,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                contentColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 12.dp, top = 8.dp)
                .size(44.dp),
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
        }
    }

    if (showSheet && book != null) {
        StatusSheet(
            entry = state.entry,
            pageCount = book.pageCount,
            onStatusSelected = onStatusSelected,
            onRemove = onRemove,
            onDismiss = { showSheet = false },
        )
    }
}

@Composable
private fun Header(
    book: Book,
    details: BookDetails?,
    entry: LibraryEntry?,
    glow: Color,
    onCoverColor: (Color) -> Unit,
    onStatusClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.9f), glow.copy(alpha = 0.3f), Color.Transparent),
                        center = Offset(size.width / 2, size.height * 0.2f),
                        radius = size.maxDimension * 0.75f,
                    ),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 56.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BookCover(
                book = book,
                modifier = Modifier.width(168.dp),
                cornerRadius = 14.dp,
                elevation = 24.dp,
                onCoverColor = onCoverColor,
            )
            Text(
                text = book.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp, lineHeight = 32.sp),
                textAlign = TextAlign.Center,
            )
            if (book.authors.isNotEmpty()) {
                Text(
                    text = book.authorsLine,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
            StatsRow(book, details)
            StatusButton(entry, onStatusClick)
            if (entry?.status == ReadingStatus.Read && entry.finishedAt != null) {
                val date = Instant.ofEpochMilli(entry.finishedAt).atZone(ZoneId.systemDefault()).toLocalDate()
                Text(
                    text = stringResource(R.string.details_finished_on, formatDate(date)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatsRow(book: Book, details: BookDetails?) {
    val stats = buildList {
        details?.averageRating?.let { add(String.format(Locale.US, "%.1f ★", it) to R.string.details_rating) }
        book.pageCount?.let { add(it.toString() to R.string.details_pages) }
        book.firstPublishedYear?.let { add(it.toString() to R.string.details_published) }
    }
    if (stats.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp),
    ) {
        stats.forEachIndexed { index, (value, labelRes) ->
            if (index > 0) {
                Box(Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outline))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp))
                Text(
                    stringResource(labelRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusButton(entry: LibraryEntry?, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Icon(entry?.status?.icon ?: Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        val label = when {
            entry == null -> stringResource(R.string.details_add_to_library)
            entry.status == ReadingStatus.Reading && entry.currentPage != null ->
                stringResource(R.string.details_reading_page, entry.currentPage)
            entry.status == ReadingStatus.Read && entry.rating != null ->
                stringResource(R.string.details_read_rating, entry.rating)
            else -> stringResource(entry.status.labelRes)
        }
        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp))
        Spacer(Modifier.width(4.dp))
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectChips(subjects: List<String>) {
    FlowRow(
        modifier = Modifier.padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        subjects.forEach { subject ->
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

@Composable
private fun About(description: String?, isLoading: Boolean) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.details_about), style = MaterialTheme.typography.titleLarge)
        when {
            description != null -> {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal, lineHeight = 24.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = if (expanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .animateContentSize()
                        .clickable { expanded = !expanded },
                )
                TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(0.dp)) {
                    Text(stringResource(if (expanded) R.string.details_show_less else R.string.details_read_more))
                }
            }
            isLoading -> repeat(3) {
                Box(Modifier.fillMaxWidth().height(14.dp).background(Color.Transparent).shimmer())
            }
            else -> Text(
                stringResource(R.string.details_no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SeriesRow(
    name: String,
    books: List<SeriesBook>,
    currentId: String,
    position: Int?,
    onBookClick: (Book) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.details_series, name),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (position != null) {
                Text(
                    text = stringResource(R.string.details_series_position, position, books.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(books, key = { _, item -> item.book.id }) { index, item ->
                val isCurrent = item.book.id == currentId
                Column(
                    modifier = Modifier
                        .width(88.dp)
                        .clickable(enabled = !isCurrent) { onBookClick(item.book) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BookCover(
                        book = item.book,
                        elevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isCurrent) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                                } else {
                                    Modifier
                                },
                            ),
                    )
                    Text(
                        text = if (isCurrent) {
                            stringResource(R.string.details_series_this_book)
                        } else {
                            stringResource(R.string.details_series_book_number, item.position ?: (index + 1).toString())
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SimilarRow(books: List<Book>, onBookClick: (Book) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.details_similar),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(books, key = { it.id }) { book ->
                Column(
                    modifier = Modifier.width(104.dp).clickable { onBookClick(book) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BookCover(book = book, modifier = Modifier.fillMaxWidth(), elevation = 6.dp)
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailsSkeleton() {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(top = 56.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.width(168.dp).height(252.dp).background(Color.Transparent, RoundedCornerShape(14.dp)).shimmer())
        Box(Modifier.fillMaxWidth(0.7f).height(28.dp).shimmer())
        Box(Modifier.fillMaxWidth(0.4f).height(18.dp).shimmer())
        Box(Modifier.fillMaxWidth().height(64.dp).shimmer())
    }
}

@Composable
private fun DetailsError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.details_error), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

@Preview(widthDp = 390, heightDp = 1200, showBackground = true, backgroundColor = 0xFF0F1115)
@Composable
private fun BookDetailsPreview() {
    val book = Book("ol:hound", "The Hound of the Baskervilles", listOf("Arthur Conan Doyle"), pageCount = 256, firstPublishedYear = 1902)
    BooklyticsTheme {
        BookDetailsContent(
            state = BookDetailsUiState(
                book = book,
                details = BookDetails(
                    book = book,
                    description = "A family legend tells of a spectral hound that haunts the Baskerville line.",
                    subjects = listOf("Detective", "Mystery", "Classics", "Gothic"),
                    averageRating = 4.1,
                    ratingsCount = 120,
                    series = SeriesInfo("sh", "Sherlock Holmes", "5"),
                ),
                series = listOf(
                    SeriesBook(Book("ol:a", "A Study in Scarlet", emptyList()), "1"),
                    SeriesBook(book, "5"),
                ),
                isLoading = false,
            ),
            onBack = {},
            onBookClick = {},
            onRetry = {},
            onStatusSelected = { _, _, _, _ -> },
            onRemove = {},
        )
    }
}
