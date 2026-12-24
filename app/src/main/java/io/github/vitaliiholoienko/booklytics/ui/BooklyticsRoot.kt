package io.github.vitaliiholoienko.booklytics.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.vitaliiholoienko.booklytics.feature.onboarding.OnboardingScreen
import io.github.vitaliiholoienko.booklytics.navigation.BooklyticsNavHost
import io.github.vitaliiholoienko.booklytics.navigation.IsbnLookupRoute
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.feature.scanner.ScanResult
import io.github.vitaliiholoienko.booklytics.feature.scanner.scanIsbn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import io.github.vitaliiholoienko.booklytics.navigation.TopLevelDestination
import io.github.vitaliiholoienko.booklytics.navigation.isInHierarchy
import io.github.vitaliiholoienko.booklytics.navigation.navigateToTopLevel
import io.github.vitaliiholoienko.booklytics.ui.components.BottomBarHeight
import io.github.vitaliiholoienko.booklytics.ui.components.GlassBottomBar
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BooklyticsRoot(
    viewModel: AppViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Crossfade(
        targetState = state,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        label = "app-root",
    ) { appState ->
        when (appState) {
            AppUiState.Loading -> Box(Modifier.fillMaxSize())
            AppUiState.Onboarding -> OnboardingScreen()
            AppUiState.Ready -> MainShell()
        }
    }
}

@Composable
private fun MainShell() {
    val navController = rememberNavController()
    val hazeState = rememberHazeState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = currentDestination == null ||
        TopLevelDestination.entries.any { currentDestination.isInHierarchy(it.routeClass) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val notIsbnMessage = stringResource(R.string.scan_not_isbn)
    val scannerFailedMessage = stringResource(R.string.scan_failed)
    val onScanClick: () -> Unit = {
        scope.launch {
            when (val result = scanIsbn(context)) {
                is ScanResult.Success -> navController.navigate(IsbnLookupRoute(result.isbn))
                ScanResult.NotAnIsbn -> snackbarHostState.showSnackbar(notIsbnMessage)
                ScanResult.Failed -> snackbarHostState.showSnackbar(scannerFailedMessage)
                ScanResult.Cancelled -> Unit
            }
        }
    }

    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentPadding = PaddingValues(bottom = BottomBarHeight + navBarInset)

    Box(Modifier.fillMaxSize()) {
        BooklyticsNavHost(
            navController = navController,
            contentPadding = contentPadding,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(MaterialTheme.colorScheme.background),
        )
        AnimatedVisibility(
            visible = showBottomBar,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            GlassBottomBar(
                currentDestination = currentDestination,
                hazeState = hazeState,
                onTabSelected = navController::navigateToTopLevel,
                onScanClick = onScanClick,
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = contentPadding.calculateBottomPadding() + 12.dp),
        )
    }
}
