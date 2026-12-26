package io.github.vitaliiholoienko.booklytics.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LibraryUiState(
    val isLoading: Boolean = true,
    val selected: ReadingStatus = ReadingStatus.Reading,
    val counts: Map<ReadingStatus, Int> = emptyMap(),
    val entries: List<LibraryEntry> = emptyList(),
) {
    val isLibraryEmpty: Boolean get() = !isLoading && counts.values.sum() == 0
}

class LibraryViewModel(
    library: LibraryRepository,
) : ViewModel() {

    private val selected = MutableStateFlow<ReadingStatus?>(null)

    val uiState: StateFlow<LibraryUiState> =
        combine(library.observeLibrary(), selected) { entries, chosen ->
            val counts = entries.groupingBy { it.status }.eachCount()
            val status = chosen ?: defaultShelf(counts)
            LibraryUiState(
                isLoading = false,
                selected = status,
                counts = counts,
                entries = entries.filter { it.status == status },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun onShelfSelected(status: ReadingStatus) {
        selected.value = status
    }

    private fun defaultShelf(counts: Map<ReadingStatus, Int>): ReadingStatus =
        ReadingStatus.entries.firstOrNull { (counts[it] ?: 0) > 0 && it == ReadingStatus.Reading }
            ?: ReadingStatus.entries.firstOrNull { (counts[it] ?: 0) > 0 }
            ?: ReadingStatus.Reading
}
