package io.github.vitaliiholoienko.booklytics.feature.profile

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vitaliiholoienko.booklytics.BuildConfig
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStats
import io.github.vitaliiholoienko.booklytics.ui.components.GenreChip
import io.github.vitaliiholoienko.booklytics.ui.labelRes
import io.github.vitaliiholoienko.booklytics.ui.theme.BooklyticsTheme
import io.github.vitaliiholoienko.booklytics.ui.theme.DefaultGlow
import org.koin.compose.viewmodel.koinViewModel
import java.util.Locale

private const val REPOSITORY_URL = "https://github.com/vitalii-holoienko/Bookly"
private const val OPEN_LIBRARY_URL = "https://openlibrary.org"

@Composable
fun ProfileScreen(
    contentPadding: PaddingValues,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(
        state = state,
        contentPadding = contentPadding,
        onGoalChange = viewModel::onGoalChange,
        onGenresChange = viewModel::onGenresChange,
    )
}

@Composable
fun ProfileContent(
    state: ProfileUiState,
    contentPadding: PaddingValues,
    onGoalChange: (Int) -> Unit,
    onGenresChange: (Set<Genre>) -> Unit,
) {
    var editGenres by rememberSaveable { mutableStateOf(false) }
    val stats = state.stats

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(DefaultGlow.copy(alpha = 0.6f), Color.Transparent),
                        center = Offset(size.width * 0.8f, 0f),
                        radius = size.width,
                    ),
                )
            }
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineSmall)
        GoalCard(
            read = stats?.readThisYear ?: 0,
            goal = state.yearlyGoal,
            year = stats?.year,
            progress = state.goalProgress,
            onGoalChange = onGoalChange,
        )
        if (stats != null) StatsGrid(stats)
        FavoriteGenres(state.favoriteGenres, onEdit = { editGenres = true })
        stats?.topSubjects?.takeIf { it.isNotEmpty() }?.let { TopSubjects(it) }
        About()
    }

    if (editGenres) {
        GenreSheet(
            initial = state.favoriteGenres,
            onSave = { genres ->
                onGenresChange(genres)
                editGenres = false
            },
            onDismiss = { editGenres = false },
        )
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .padding(20.dp),
    ) { content() }
}

@Composable
private fun GoalCard(read: Int, goal: Int, year: Int?, progress: Float, onGoalChange: (Int) -> Unit) {
    val animated by animateFloatAsState(progress, tween(800), label = "goal")
    val track = MaterialTheme.colorScheme.outline
    val fill = MaterialTheme.colorScheme.primary
    val goalDescription = stringResource(R.string.profile_goal_progress, read, goal)
    Card {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(104.dp).semantics { contentDescription = goalDescription }) {
                Canvas(Modifier.size(104.dp)) {
                    val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(track, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = stroke)
                    drawArc(fill, startAngle = -90f, sweepAngle = 360f * animated, useCenter = false, style = stroke)
                }
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = year?.let { stringResource(R.string.profile_goal_title, it) } ?: stringResource(R.string.profile_goal_title_plain),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.profile_goal_progress, read, goal),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(onClick = { onGoalChange(goal - 1) }, enabled = goal > 1) {
                        Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_goal_decrease))
                    }
                    FilledTonalIconButton(onClick = { onGoalChange(goal + 1) }) {
                        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_goal_increase))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(stats: ReadingStats) {
    val items = listOf(
        stats.readingNow.toString() to R.string.profile_stat_reading,
        stats.wantToRead.toString() to R.string.profile_stat_want,
        stats.pagesThisYear.toString() to R.string.profile_stat_pages,
        (stats.averageRating?.let { String.format(Locale.US, "%.1f ★", it) } ?: "—") to R.string.profile_stat_rating,
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (value, label) ->
                    Card(Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp))
                            Text(
                                stringResource(label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FavoriteGenres(genres: Set<Genre>, onEdit: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.profile_genres), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = onEdit) { Text(stringResource(R.string.profile_edit)) }
        }
        if (genres.isEmpty()) {
            Text(
                stringResource(R.string.profile_genres_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                genres.sortedBy { it.ordinal }.forEach { Pill(stringResource(it.labelRes)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopSubjects(subjects: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.profile_top_subjects), style = MaterialTheme.typography.titleLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            subjects.forEach { Pill(it) }
        }
    }
}

@Composable
private fun Pill(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

@Composable
private fun About() {
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.profile_about), style = MaterialTheme.typography.titleLarge)
        AboutRow(stringResource(R.string.profile_version, BuildConfig.VERSION_NAME))
        AboutRow(stringResource(R.string.profile_data_source)) { uriHandler.openUri(OPEN_LIBRARY_URL) }
        AboutRow(stringResource(R.string.profile_source_code)) { uriHandler.openUri(REPOSITORY_URL) }
        AboutRow(stringResource(R.string.profile_fonts))
    }
}

@Composable
private fun AboutRow(text: String, onClick: (() -> Unit)? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 10.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GenreSheet(initial: Set<Genre>, onSave: (Set<Genre>) -> Unit, onDismiss: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(initial.map { it.name }.toSet()) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.profile_genres), style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Genre.entries.forEach { genre ->
                    GenreChip(
                        genre = genre,
                        selected = genre.name in selected,
                        onClick = { selected = if (genre.name in selected) selected - genre.name else selected + genre.name },
                    )
                }
            }
            Button(
                onClick = { onSave(Genre.entries.filter { it.name in selected }.toSet()) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 1100, showBackground = true, backgroundColor = 0xFF0F1115)
@Composable
private fun ProfilePreview() {
    BooklyticsTheme {
        ProfileContent(
            state = ProfileUiState(
                isLoading = false,
                stats = ReadingStats(2026, 9, 2840, 2, 7, 18, 4.2, listOf("Fantasy", "Mystery")),
                yearlyGoal = 24,
                favoriteGenres = setOf(Genre.Fantasy, Genre.Mystery, Genre.Horror),
            ),
            contentPadding = PaddingValues(bottom = 88.dp),
            onGoalChange = {},
            onGenresChange = {},
        )
    }
}
