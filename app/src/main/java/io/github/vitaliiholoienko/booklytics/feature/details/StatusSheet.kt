package io.github.vitaliiholoienko.booklytics.feature.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.FinishDate
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.ui.icon
import io.github.vitaliiholoienko.booklytics.ui.labelRes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private enum class SheetStep { Choose, Page, Finish }

private enum class FinishMode { Today, On, Unknown }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusSheet(
    entry: LibraryEntry?,
    pageCount: Int?,
    onStatusSelected: (ReadingStatus, Int?, Int?, FinishDate) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var step by rememberSaveable { mutableStateOf(SheetStep.Choose) }
    var pendingStatus by rememberSaveable { mutableStateOf(ReadingStatus.Reading) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
            when (step) {
                SheetStep.Choose -> ChooseStatus(
                    current = entry?.status,
                    canRemove = entry != null,
                    onChoose = { status ->
                        when (status) {
                            ReadingStatus.Reading, ReadingStatus.Paused, ReadingStatus.Dropped -> {
                                pendingStatus = status
                                step = SheetStep.Page
                            }
                            ReadingStatus.Read -> step = SheetStep.Finish
                            ReadingStatus.WantToRead -> {
                                onStatusSelected(status, null, null, FinishDate.Unknown)
                                onDismiss()
                            }
                        }
                    },
                    onRemove = {
                        onRemove()
                        onDismiss()
                    },
                )
                SheetStep.Page -> PageStep(
                    status = pendingStatus,
                    initialPage = entry?.currentPage,
                    pageCount = pageCount,
                    onSave = { page ->
                        onStatusSelected(pendingStatus, page, entry?.rating, FinishDate.Unknown)
                        onDismiss()
                    },
                )
                SheetStep.Finish -> FinishStep(
                    initialRating = entry?.rating,
                    initialFinish = entry.initialFinish(),
                    onSave = { rating, finished ->
                        onStatusSelected(ReadingStatus.Read, null, rating, finished)
                        onDismiss()
                    },
                )
            }
        }
    }
}

@Composable
private fun ChooseStatus(
    current: ReadingStatus?,
    canRemove: Boolean,
    onChoose: (ReadingStatus) -> Unit,
    onRemove: () -> Unit,
) {
    Text(
        text = stringResource(R.string.status_sheet_title),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
    )
    val itemColors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ReadingStatus.entries.forEach { status ->
        ListItem(
            headlineContent = { Text(stringResource(status.labelRes), style = MaterialTheme.typography.bodyLarge) },
            leadingContent = { Icon(status.icon, contentDescription = null) },
            trailingContent = {
                if (status == current) Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            colors = itemColors,
            modifier = Modifier.clickable { onChoose(status) },
        )
    }
    if (canRemove) {
        ListItem(
            headlineContent = { Text(stringResource(R.string.status_remove), color = MaterialTheme.colorScheme.error) },
            leadingContent = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            colors = itemColors,
            modifier = Modifier.clickable(onClick = onRemove),
        )
    }
}

@Composable
private fun PageStep(
    status: ReadingStatus,
    initialPage: Int?,
    pageCount: Int?,
    onSave: (Int?) -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialPage?.toString().orEmpty()) }
    val page = text.toIntOrNull()
    val isValid = text.isEmpty() || (page != null && page >= 0 && (pageCount == null || page <= pageCount))

    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.status_page_title, stringResource(status.labelRes)), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = text,
            onValueChange = { value -> text = value.filter(Char::isDigit).take(5) },
            label = { Text(stringResource(R.string.status_page_label)) },
            supportingText = pageCount?.let { { Text(pluralStringResource(R.plurals.status_page_of, it, it)) } },
            isError = !isValid,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { onSave(page) },
            enabled = isValid,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(R.string.action_save))
        }
    }
}

private fun LibraryEntry?.initialFinish(): FinishDate = when {
    this == null || status != ReadingStatus.Read -> FinishDate.Today
    finishedAt == null -> FinishDate.Unknown
    else -> FinishDate.On(Instant.ofEpochMilli(finishedAt).atZone(ZoneId.systemDefault()).toLocalDate())
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FinishStep(
    initialRating: Int?,
    initialFinish: FinishDate,
    onSave: (Int?, FinishDate) -> Unit,
) {
    var rating by rememberSaveable { mutableIntStateOf(initialRating ?: 0) }
    var mode by rememberSaveable {
        mutableStateOf(
            when (initialFinish) {
                FinishDate.Today -> FinishMode.Today
                is FinishDate.On -> FinishMode.On
                FinishDate.Unknown -> FinishMode.Unknown
            },
        )
    }
    var pickedDay by rememberSaveable {
        mutableLongStateOf((initialFinish as? FinishDate.On)?.date?.toEpochDay() ?: LocalDate.now().toEpochDay())
    }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val pickedDate = LocalDate.ofEpochDay(pickedDay)

    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.status_rating_title), style = MaterialTheme.typography.titleLarge)
        Row {
            (1..5).forEach { value ->
                IconButton(onClick = { rating = if (rating == value) 0 else value }) {
                    Icon(
                        imageVector = if (value <= rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = pluralStringResource(R.plurals.cd_rating_stars, value, value),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.status_finished_when),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FinishChip(stringResource(R.string.status_finished_today), mode == FinishMode.Today) { mode = FinishMode.Today }
            FinishChip(
                label = if (mode == FinishMode.On) formatDate(pickedDate) else stringResource(R.string.status_finished_pick),
                selected = mode == FinishMode.On,
                icon = Icons.Rounded.CalendarMonth,
            ) { showPicker = true }
            FinishChip(stringResource(R.string.status_finished_unknown), mode == FinishMode.Unknown) { mode = FinishMode.Unknown }
        }
        Button(
            onClick = {
                val finished = when (mode) {
                    FinishMode.Today -> FinishDate.Today
                    FinishMode.On -> FinishDate.On(pickedDate)
                    FinishMode.Unknown -> FinishDate.Unknown
                }
                onSave(rating.takeIf { it > 0 }, finished)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(if (rating > 0) R.string.action_save else R.string.status_rating_skip))
        }
    }

    if (showPicker) {
        FinishDatePicker(
            initial = pickedDate,
            onPicked = { date ->
                pickedDay = date.toEpochDay()
                mode = if (date == LocalDate.now()) FinishMode.Today else FinishMode.On
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
}

@Composable
private fun FinishChip(
    label: String,
    selected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = icon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) } },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinishDatePicker(
    initial: LocalDate,
    onPicked: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = LocalDate.now()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.toUtcMillis(),
        yearRange = 1900..today.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= today.toUtcMillis()
            override fun isSelectableYear(year: Int) = year <= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPicked(it.toUtcDate()) } ?: onDismiss() },
                enabled = state.selectedDateMillis != null,
            ) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    ) {
        DatePicker(state = state, showModeToggle = true)
    }
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toUtcDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

internal fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
