package io.github.vitaliiholoienko.booklytics.feature.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.ui.components.BookCover
import io.github.vitaliiholoienko.booklytics.ui.icon
import io.github.vitaliiholoienko.booklytics.ui.labelRes
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LibraryScreen(
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    viewModel: LibraryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LibraryContent(state, contentPadding, onBookClick, viewModel::onShelfSelected)
}

@Composable
fun LibraryContent(
    state: LibraryUiState,
    contentPadding: PaddingValues,
    onBookClick: (Book) -> Unit,
    onShelfSelected: (ReadingStatus) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "title") {
            Text(stringResource(R.string.library_title), style = MaterialTheme.typography.headlineSmall)
        }
        item(span = { GridItemSpan(maxLineSpan) }, key = "shelves") {
            ShelfChips(state, onShelfSelected)
        }
        when {
            state.isLibraryEmpty -> item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                EmptyMessage(R.string.library_empty_title, R.string.library_empty_body)
            }
            !state.isLoading && state.entries.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }, key = "empty_shelf") {
                EmptyMessage(R.string.library_empty_shelf_title, R.string.library_empty_shelf_body)
            }
            else -> items(state.entries, key = { it.book.id }) { entry ->
                ShelfBook(entry, onClick = { onBookClick(entry.book) })
            }
        }
    }
}

@Composable
private fun ShelfChips(state: LibraryUiState, onShelfSelected: (ReadingStatus) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(ReadingStatus.entries, key = { it.name }) { status ->
            val selected = status == state.selected
            val count = state.counts[status] ?: 0
            FilterChip(
                selected = selected,
                onClick = { onShelfSelected(status) },
                leadingIcon = { Icon(status.icon, contentDescription = null) },
                label = { Text("${stringResource(status.labelRes)} · $count", style = MaterialTheme.typography.labelLarge) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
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
}

@Composable
private fun ShelfBook(entry: LibraryEntry, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BookCover(book = entry.book, modifier = Modifier.fillMaxWidth(), elevation = 6.dp)
        Text(
            text = entry.book.title,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val pages = entry.book.pageCount
        val page = entry.currentPage
        if (entry.status == ReadingStatus.Reading && pages != null && pages > 0 && page != null) {
            LinearProgressIndicator(
                progress = { (page.toFloat() / pages).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
        }
        entry.rating?.let {
            Text("★".repeat(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun EmptyMessage(titleRes: Int, bodyRes: Int) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(titleRes), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            stringResource(bodyRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
