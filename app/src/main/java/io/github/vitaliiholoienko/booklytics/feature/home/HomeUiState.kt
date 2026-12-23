package io.github.vitaliiholoienko.booklytics.feature.home

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead

/**
 * Everything the Home screen can show, as ONE immutable object.
 *
 * Sealed interface = a closed list of states. `when (state)` in the UI must handle all
 * of them, so "forgot to show an error" becomes a compile error instead of a blank screen.
 */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val currentRead: CurrentRead?,
        val sections: List<BookSection>,
    ) : HomeUiState

    data object Error : HomeUiState
}

/** A horizontal row of covers. The title comes from [type] in the UI (string resources). */
data class BookSection(
    val type: SectionType,
    val books: List<Book>,
)

enum class SectionType { PickedForYou, Trending, PopularThisMonth }
