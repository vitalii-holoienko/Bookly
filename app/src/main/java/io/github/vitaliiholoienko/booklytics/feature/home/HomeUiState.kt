package io.github.vitaliiholoienko.booklytics.feature.home

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.model.Genre

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val currentReads: List<CurrentRead>,
        val rows: List<HomeRow>,
    ) : HomeUiState

    data object Error : HomeUiState
}

sealed interface HomeRow {
    val key: String

    data class Books(val section: BookSection) : HomeRow {
        override val key: String get() = section.type.name
    }

    data class GenreTop(
        val genres: List<Genre>,
        val selected: Genre,
        val books: List<Book>?,
        val failed: Boolean,
    ) : HomeRow {
        override val key: String get() = "genre_top"
        val isLoading: Boolean get() = books == null && !failed
    }
}

data class BookSection(
    val type: SectionType,
    val books: List<Book>,
)

enum class SectionType { PickedForYou, PopularPicks, Trending, MostWanted, NewThisYear }
