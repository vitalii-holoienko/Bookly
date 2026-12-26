package io.github.vitaliiholoienko.booklytics.feature.home

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.ui.labelRes
import io.github.vitaliiholoienko.booklytics.ui.components.BookCover
import io.github.vitaliiholoienko.booklytics.ui.components.shimmer
import io.github.vitaliiholoienko.booklytics.ui.theme.BooklyticsTheme
import io.github.vitaliiholoienko.booklytics.ui.theme.DefaultGlow
import io.github.vitaliiholoienko.booklytics.ui.theme.coverColorFor
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalTime

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        state = state,
        contentPadding = contentPadding,
        onBookClick = onBookClick,
        onRetry = viewModel::onRetry,
        onGenreSelected = viewModel::onGenreSelected,
        modifier = modifier,
    )
}

@Composable
fun HomeScreenContent(
    state: HomeUiState,
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    onRetry: () -> Unit,
    onGenreSelected: (Genre) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        HomeUiState.Loading -> HomeLoading(modifier)
        HomeUiState.Error -> HomeError(onRetry, modifier)
        is HomeUiState.Content -> HomeFeed(state, contentPadding, onBookClick, onGenreSelected, modifier)
    }
}

@Composable
private fun HomeFeed(
    state: HomeUiState.Content,
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    onGenreSelected: (Genre) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item(key = "header") {
            GlowHeader(currentReads = state.currentReads, onBookClick = onBookClick)
        }
        items(state.rows, key = { it.key }) { row ->
            when (row) {
                is HomeRow.Books -> BookSectionRow(section = row.section, onBookClick = onBookClick)
                is HomeRow.GenreTop -> GenreTopRow(row, onGenreSelected = onGenreSelected, onBookClick = onBookClick)
            }
        }
    }
}

@Composable
private fun GlowHeader(
    currentReads: List<CurrentRead>,
    onBookClick: (Book) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { currentReads.size })
    val coverColors = remember { mutableStateMapOf<String, Color>() }
    val shown = currentReads.getOrNull(pagerState.currentPage)
    val targetGlow = shown?.let { coverColors[it.book.id] ?: lerp(coverColorFor(it.book.id), Color.White, 0.12f) }
        ?: DefaultGlow
    val glow by animateColorAsState(targetGlow, tween(600), label = "home-glow")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.85f), glow.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(x = size.width * 0.3f, y = 0f),
                        radius = size.maxDimension * 1.1f,
                    ),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            GreetingRow(modifier = Modifier.padding(horizontal = 20.dp))
            if (currentReads.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    pageSpacing = 16.dp,
                    verticalAlignment = Alignment.Bottom,
                    key = { currentReads[it].book.id },
                ) { page ->
                    val currentRead = currentReads[page]
                    ContinueReadingCard(
                        currentRead = currentRead,
                        onContinue = { onBookClick(currentRead.book) },
                        onCoverColor = { coverColors[currentRead.book.id] = lerp(it, Color.White, 0.08f) },
                    )
                }
                if (currentReads.size > 1) {
                    PagerDots(
                        count = currentReads.size,
                        selected = pagerState.currentPage,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
    }
}

@Composable
private fun PagerDots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.home_reading_position, selected + 1, count)
    Row(
        modifier = modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val active = index == selected
            val width by animateDpAsState(if (active) 18.dp else 6.dp, tween(250), label = "dot")
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(
                        if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    ),
            )
        }
    }
}

@Composable
private fun GreetingRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(greetingFor(LocalTime.now().hour)),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        )
        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(R.string.cd_notifications),
            )
        }
    }
}

@StringRes
internal fun greetingFor(hour: Int): Int = when (hour) {
    in 5..11 -> R.string.home_greeting_morning
    in 12..17 -> R.string.home_greeting_afternoon
    in 18..22 -> R.string.home_greeting_evening
    else -> R.string.home_greeting_night
}

@Composable
private fun ContinueReadingCard(
    currentRead: CurrentRead,
    onContinue: () -> Unit,
    onCoverColor: (Color) -> Unit,
) {
    val book = currentRead.book
    Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        BookCover(book = book, modifier = Modifier.width(128.dp), elevation = 20.dp, onCoverColor = onCoverColor)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.home_continue).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = book.title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            val progress = currentRead.progress
            if (progress != null) {
                Text(
                    text = stringResource(
                        R.string.home_progress,
                        (progress * 100).toInt(),
                        currentRead.currentPage,
                        book.pageCount ?: 0,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
            }
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.background,
                ),
            ) {
                Text(stringResource(R.string.home_keep_reading), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun BookSectionRow(
    section: BookSection,
    onBookClick: (Book) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(section.type.titleRes), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = {}) {
                Text(stringResource(R.string.home_see_all))
            }
        }
        BookCarousel(books = section.books, onBookClick = onBookClick)
    }
}

@Composable
private fun BookCarousel(
    books: List<Book>,
    onBookClick: (Book) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(books, key = { it.id }) { book ->
            BookCard(book = book, onClick = { onBookClick(book) })
        }
    }
}

@Composable
private fun GenreTopRow(
    row: HomeRow.GenreTop,
    onGenreSelected: (Genre) -> Unit,
    onBookClick: (Book) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.home_section_top_in_genre, stringResource(row.selected.labelRes)),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(row.genres, key = { it.name }) { genre ->
                val selected = genre == row.selected
                FilterChip(
                    selected = selected,
                    onClick = { onGenreSelected(genre) },
                    label = { Text(stringResource(genre.labelRes), style = MaterialTheme.typography.labelLarge) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = MaterialTheme.colorScheme.outline,
                        selectedBorderColor = Color.Transparent,
                    ),
                )
            }
        }
        when {
            row.isLoading -> Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(4) { SkeletonBox(Modifier.width(104.dp).height(156.dp)) }
            }
            row.failed -> Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_genre_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { onGenreSelected(row.selected) }) {
                    Text(stringResource(R.string.action_retry))
                }
            }
            else -> BookCarousel(books = row.books.orEmpty(), onBookClick = onBookClick)
        }
    }
}

@Composable
private fun BookCard(
    book: Book,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(104.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BookCover(book = book, modifier = Modifier.fillMaxWidth(), elevation = 6.dp)
        Text(
            text = book.authorsLine,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@get:StringRes
private val SectionType.titleRes: Int
    get() = when (this) {
        SectionType.PickedForYou -> R.string.home_section_picked
        SectionType.PopularPicks -> R.string.home_section_popular_picks
        SectionType.Trending -> R.string.home_section_trending
        SectionType.MostWanted -> R.string.home_section_most_wanted
        SectionType.NewThisYear -> R.string.home_section_new_this_year
    }

@Composable
private fun HomeLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SkeletonBox(Modifier.width(140.dp).height(20.dp))
        repeat(3) {
            Spacer(Modifier.height(12.dp))
            SkeletonBox(Modifier.width(160.dp).height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { SkeletonBox(Modifier.width(104.dp).height(156.dp)) }
            }
        }
    }
}

@Composable
private fun SkeletonBox(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).shimmer())
}

@Composable
private fun HomeError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.home_error_title), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.home_error_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

private val previewBooks = listOf(
    Book("p1", "The Moonstone", listOf("Wilkie Collins")),
    Book("p2", "Dracula", listOf("Bram Stoker")),
    Book("p3", "The Time Machine", listOf("H. G. Wells")),
    Book("p4", "Frankenstein", listOf("Mary Shelley")),
)

@Preview(widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFF0F1115)
@Composable
private fun HomeContentPreview() {
    BooklyticsTheme {
        HomeScreenContent(
            state = HomeUiState.Content(
                currentReads = listOf(
                    CurrentRead(
                        Book("hound", "The Hound of the Baskervilles", listOf("Arthur Conan Doyle"), pageCount = 380),
                        currentPage = 142,
                    ),
                    CurrentRead(Book("dune", "Dune", listOf("Frank Herbert"), pageCount = 600), currentPage = 410),
                ),
                rows = listOf(
                    HomeRow.Books(BookSection(SectionType.PickedForYou, previewBooks)),
                    HomeRow.GenreTop(Genre.entries, Genre.Fantasy, previewBooks.reversed(), failed = false),
                ),
            ),
            contentPadding = PaddingValues(bottom = 88.dp),
            onBookClick = {},
            onRetry = {},
            onGenreSelected = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFF0F1115)
@Composable
private fun HomeLoadingPreview() {
    BooklyticsTheme { HomeScreenContent(HomeUiState.Loading, PaddingValues(), {}, {}, {}) }
}
