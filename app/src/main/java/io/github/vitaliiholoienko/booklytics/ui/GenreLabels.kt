package io.github.vitaliiholoienko.booklytics.ui

import androidx.annotation.StringRes
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.Genre

@get:StringRes
val Genre.labelRes: Int
    get() = when (this) {
        Genre.Fantasy -> R.string.genre_fantasy
        Genre.ScienceFiction -> R.string.genre_science_fiction
        Genre.Mystery -> R.string.genre_mystery
        Genre.Thriller -> R.string.genre_thriller
        Genre.Romance -> R.string.genre_romance
        Genre.Horror -> R.string.genre_horror
        Genre.HistoricalFiction -> R.string.genre_historical_fiction
        Genre.Classics -> R.string.genre_classics
        Genre.YoungAdult -> R.string.genre_young_adult
        Genre.Biography -> R.string.genre_biography
        Genre.SelfHelp -> R.string.genre_self_help
        Genre.Business -> R.string.genre_business
        Genre.Psychology -> R.string.genre_psychology
        Genre.Philosophy -> R.string.genre_philosophy
    }
