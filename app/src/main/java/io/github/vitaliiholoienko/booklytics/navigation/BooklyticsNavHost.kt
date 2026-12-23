package io.github.vitaliiholoienko.booklytics.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.feature.home.HomeScreen
import io.github.vitaliiholoienko.booklytics.ui.components.PlaceholderScreen

@Composable
fun BooklyticsNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen(
                contentPadding = contentPadding,
                onBookClick = { /* Step 4: navController.navigate(BookDetailsRoute(it.id)) */ },
            )
        }
        composable<SearchRoute> { PlaceholderScreen(R.string.nav_search, contentPadding) }
        composable<LibraryRoute> { PlaceholderScreen(R.string.nav_library, contentPadding) }
        composable<ProfileRoute> { PlaceholderScreen(R.string.nav_profile, contentPadding) }
        composable<ScannerRoute> { PlaceholderScreen(R.string.nav_scan, contentPadding) }
    }
}

/**
 * Standard bottom-navigation behaviour:
 * - popUpTo(start) { saveState = true }: tabs don't pile up on the back stack;
 *   Back from any tab goes to Home, then exits. The tab we leave keeps its state.
 * - launchSingleTop: tapping the current tab again does not create a second copy.
 * - restoreState: coming back to a tab restores its scroll position and inner screens.
 */
fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** True if [routeClass] is this destination or one of its parents (nested graphs). */
fun NavDestination?.isInHierarchy(routeClass: kotlin.reflect.KClass<*>): Boolean =
    this?.hierarchy?.any { it.hasRoute(routeClass) } == true
