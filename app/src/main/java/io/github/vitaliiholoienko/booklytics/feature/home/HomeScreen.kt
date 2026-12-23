package io.github.vitaliiholoienko.booklytics.feature.home

import androidx.annotation.StringRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import io.github.vitaliiholoienko.booklytics.ui.components.BookCover
import io.github.vitaliiholoienko.booklytics.ui.theme.BooklyticsTheme
import io.github.vitaliiholoienko.booklytics.ui.theme.DefaultGlow
import io.github.vitaliiholoienko.booklytics.ui.theme.coverColorFor
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalTime

/**
 * STATEFUL entry point: gets the ViewModel from Koin and collects its state.
 * Only this function knows about the ViewModel.
 */
@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    // collectAsStateWithLifecycle stops collecting when the app goes to background
    // (plain collectAsState would keep working and waste battery).
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        state = state,
        contentPadding = contentPadding,
        onBookClick = onBookClick,
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

/**
 * STATELESS UI: takes plain data and callbacks. No ViewModel, no Koin —
 * so it works in @Preview and in UI tests with any state we want.
 */
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        HomeUiState.Loading -> HomeLoading(modifier)
        HomeUiState.Error -> HomeError(onRetry, modifier)
        is HomeUiState.Content -> HomeFeed(state, contentPadding, onBookClick, modifier)
    }
}

@Composable
private fun HomeFeed(
    state: HomeUiState.Content,
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        // Bottom padding = height of the glass bar, so the last row can scroll out from under it.
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item(key = "header") {
            GlowHeader(currentRead = state.currentRead, onBookClick = onBookClick)
        }
        // `key` lets Compose keep each row's scroll position when the list changes.
        items(state.sections, key = { it.type }) { section ->
            BookSectionRow(section = section, onBookClick = onBookClick)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Header: greeting + "Continue reading" over a soft glow in the book's color
// ---------------------------------------------------------------------------------------------

@Composable
private fun GlowHeader(
    currentRead: CurrentRead?,
    onBookClick: (Book) -> Unit,
) {
    // Placeholder: derived from the placeholder cover color. In a later step we extract it
    // from the real cover image with androidx.palette, so every book gets its own glow.
    val glow = currentRead
        ?.let { lerp(coverColorFor(it.book.id), Color.White, 0.12f) }
        ?: DefaultGlow

    Box(
        modifier = Modifier
            .fillMaxWidth()
            // drawBehind paints in the draw phase only: no extra layout node, no recomposition
            // when it redraws. The gradient fades to transparent, so it blends into the background.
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
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            GreetingRow()
            if (currentRead != null) {
                ContinueReadingCard(currentRead, onContinue = { onBookClick(currentRead.book) })
            } else {
                EmptyCurrentRead()
            }
        }
    }
}

@Composable
private fun GreetingRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(greetingFor(LocalTime.now().hour)),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        )
        IconButton(onClick = { /* Notifications: later step */ }) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(R.string.cd_notifications),
            )
        }
    }
}

/** Pure function → trivial to unit test. */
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
) {
    val book = currentRead.book
    Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        BookCover(book = book, modifier = Modifier.width(128.dp), elevation = 20.dp)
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
                    progress = { progress }, // lambda: read in draw phase, cheap to animate later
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
private fun EmptyCurrentRead() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(stringResource(R.string.home_empty_title), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.home_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Sections: title row + horizontal carousel of covers
// ---------------------------------------------------------------------------------------------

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
            TextButton(onClick = { /* "See all" list: later step */ }) {
                Text(stringResource(R.string.home_see_all))
            }
        }
        LazyRow(
            // contentPadding instead of Modifier.padding: the first cover starts aligned with the
            // title, but covers still scroll all the way to the screen edge.
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(section.books, key = { it.id }) { book ->
                BookCard(book = book, onClick = { onBookClick(book) })
            }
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
            .clip(RoundedCornerShape(12.dp))
            // clickable merges the children's text for TalkBack: "Dracula, Bram Stoker, button".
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
        SectionType.Trending -> R.string.home_section_trending
        SectionType.PopularThisMonth -> R.string.home_section_popular_month
    }

// ---------------------------------------------------------------------------------------------
// Loading and error
// ---------------------------------------------------------------------------------------------

@Composable
private fun HomeLoading(modifier: Modifier = Modifier) {
    // Skeleton instead of a spinner: the layout does not jump when content arrives,
    // and the screen feels faster even with the same load time.
    val pulse by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "skeleton-alpha",
    )
    val block = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .alpha(pulse),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            SkeletonBox(block, Modifier.width(128.dp).height(192.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(Modifier.height(60.dp))
                SkeletonBox(block, Modifier.fillMaxWidth().height(24.dp))
                SkeletonBox(block, Modifier.fillMaxWidth(0.6f).height(14.dp))
                SkeletonBox(block, Modifier.fillMaxWidth().height(40.dp))
            }
        }
        repeat(2) {
            Spacer(Modifier.height(12.dp))
            SkeletonBox(block, Modifier.width(140.dp).height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { SkeletonBox(block, Modifier.width(104.dp).height(156.dp)) }
            }
        }
    }
}

@Composable
private fun SkeletonBox(color: Color, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(color))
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

// ---------------------------------------------------------------------------------------------
// Previews (Android Studio → Split/Design view). They use the stateless function only.
// ---------------------------------------------------------------------------------------------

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
                currentRead = CurrentRead(
                    Book("hound", "The Hound of the Baskervilles", listOf("Arthur Conan Doyle"), pageCount = 380),
                    currentPage = 142,
                ),
                sections = listOf(
                    BookSection(SectionType.PickedForYou, previewBooks),
                    BookSection(SectionType.Trending, previewBooks.reversed()),
                ),
            ),
            contentPadding = PaddingValues(bottom = 88.dp),
            onBookClick = {},
            onRetry = {},
        )
    }
}

@Preview(widthDp = 390, heightDp = 844, showBackground = true, backgroundColor = 0xFF0F1115)
@Composable
private fun HomeLoadingPreview() {
    BooklyticsTheme { HomeScreenContent(HomeUiState.Loading, PaddingValues(), {}, {}) }
}
