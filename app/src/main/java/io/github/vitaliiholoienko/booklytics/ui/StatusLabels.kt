package io.github.vitaliiholoienko.booklytics.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus

@get:StringRes
val ReadingStatus.labelRes: Int
    get() = when (this) {
        ReadingStatus.WantToRead -> R.string.status_want_to_read
        ReadingStatus.Reading -> R.string.status_reading
        ReadingStatus.Paused -> R.string.status_paused
        ReadingStatus.Read -> R.string.status_read
        ReadingStatus.Dropped -> R.string.status_dropped
    }

val ReadingStatus.icon: ImageVector
    get() = when (this) {
        ReadingStatus.WantToRead -> Icons.Rounded.BookmarkAdd
        ReadingStatus.Reading -> Icons.Rounded.AutoStories
        ReadingStatus.Paused -> Icons.Rounded.PauseCircle
        ReadingStatus.Read -> Icons.Rounded.CheckCircle
        ReadingStatus.Dropped -> Icons.Rounded.Block
    }
