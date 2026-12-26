package io.github.vitaliiholoienko.booklytics.feature.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface IsbnLookupUiState {
    data object Loading : IsbnLookupUiState
    data class Found(val bookId: String) : IsbnLookupUiState
    data object NotFound : IsbnLookupUiState
    data object Error : IsbnLookupUiState
}

class IsbnLookupViewModel(
    private val isbn: String,
    private val books: BookRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<IsbnLookupUiState>(IsbnLookupUiState.Loading)
    val uiState: StateFlow<IsbnLookupUiState> = _uiState.asStateFlow()

    init {
        lookup()
    }

    fun onRetry() = lookup()

    private fun lookup() {
        _uiState.value = IsbnLookupUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                books.findByIsbn(isbn)
                    ?.let { IsbnLookupUiState.Found(it.id) }
                    ?: IsbnLookupUiState.NotFound
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                IsbnLookupUiState.Error
            }
        }
    }
}
