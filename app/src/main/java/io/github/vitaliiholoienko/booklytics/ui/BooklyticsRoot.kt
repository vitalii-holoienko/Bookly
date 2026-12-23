package io.github.vitaliiholoienko.booklytics.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.vitaliiholoienko.booklytics.navigation.BooklyticsNavHost
import io.github.vitaliiholoienko.booklytics.navigation.ScannerRoute
import io.github.vitaliiholoienko.booklytics.navigation.TopLevelDestination
import io.github.vitaliiholoienko.booklytics.navigation.isInHierarchy
import io.github.vitaliiholoienko.booklytics.navigation.navigateToTopLevel
import io.github.vitaliiholoienko.booklytics.ui.components.BottomBarHeight
import io.github.vitaliiholoienko.booklytics.ui.components.GlassBottomBar

/**
 * App shell: screens + floating glass bar.
 *
 * Why a Box and not Scaffold(bottomBar = ...)? Scaffold puts the bar BELOW the content area,
 * so nothing can scroll under it — and then there is nothing for the glass to blur.
 * In a Box the NavHost fills the whole screen and the bar floats on top.
 * The price: each screen must add bottom padding itself — that's what [contentPadding] is for.
 */
@Composable
fun BooklyticsRoot() {
    val navController = rememberNavController()
    val hazeState = rememberHazeState()

    // Recomposes whenever the user navigates, so the bar knows which tab is selected.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = currentDestination == null ||
        TopLevelDestination.entries.any { currentDestination.isInHierarchy(it.routeClass) }

    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentPadding = PaddingValues(bottom = BottomBarHeight + navBarInset)

    Box(Modifier.fillMaxSize()) {
        BooklyticsNavHost(
            navController = navController,
            contentPadding = contentPadding,
            modifier = Modifier
                .fillMaxSize()
                // hazeSource BEFORE background: the background must be part of what gets captured,
                // otherwise the blur would see a transparent hole where the background is.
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
                onScanClick = { navController.navigate(ScannerRoute) },
            )
        }
    }
}
