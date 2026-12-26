package io.github.vitaliiholoienko.booklytics.feature.scanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vitaliiholoienko.booklytics.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun IsbnLookupScreen(
    isbn: String,
    onFound: (String) -> Unit,
    onSearchInstead: () -> Unit,
    onBack: () -> Unit,
    viewModel: IsbnLookupViewModel = koinViewModel(key = isbn) { parametersOf(isbn) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnFound by rememberUpdatedState(onFound)

    LaunchedEffect(state) {
        (state as? IsbnLookupUiState.Found)?.let { currentOnFound(it.bookId) }
    }

    Box(Modifier.fillMaxSize()) {
        IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(8.dp)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            when (state) {
                IsbnLookupUiState.Loading, is IsbnLookupUiState.Found -> {
                    CircularProgressIndicator(Modifier.size(40.dp))
                    Text(stringResource(R.string.isbn_looking_up, isbn), style = MaterialTheme.typography.bodyLarge)
                }
                IsbnLookupUiState.NotFound -> {
                    Text(
                        text = stringResource(R.string.isbn_not_found, isbn),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = onSearchInstead) { Text(stringResource(R.string.isbn_search_instead)) }
                }
                IsbnLookupUiState.Error -> {
                    Text(
                        text = stringResource(R.string.isbn_error),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = viewModel::onRetry) { Text(stringResource(R.string.action_retry)) }
                    OutlinedButton(onClick = onSearchInstead) { Text(stringResource(R.string.isbn_search_instead)) }
                }
            }
        }
    }
}
