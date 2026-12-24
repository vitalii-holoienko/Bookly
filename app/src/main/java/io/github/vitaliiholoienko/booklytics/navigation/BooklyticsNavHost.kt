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
import androidx.navigation.toRoute
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.feature.details.BookDetailsScreen
import io.github.vitaliiholoienko.booklytics.feature.home.HomeScreen
import io.github.vitaliiholoienko.booklytics.feature.library.LibraryScreen
import io.github.vitaliiholoienko.booklytics.feature.scanner.IsbnLookupScreen
import io.github.vitaliiholoienko.booklytics.feature.search.SearchScreen
import io.github.vitaliiholoienko.booklytics.ui.components.PlaceholderScreen

@Composable
fun BooklyticsNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val openBook: (Book) -> Unit = { book -> navController.navigate(BookDetailsRoute(book.id)) }
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen(contentPadding = contentPadding, onBookClick = openBook)
        }
        composable<SearchRoute> {
            SearchScreen(contentPadding = contentPadding, onBookClick = openBook)
        }
        composable<LibraryRoute> {
            LibraryScreen(contentPadding = contentPadding, onBookClick = openBook)
        }
        composable<ProfileRoute> { PlaceholderScreen(R.string.nav_profile, contentPadding) }
        composable<IsbnLookupRoute> { entry ->
            IsbnLookupScreen(
                isbn = entry.toRoute<IsbnLookupRoute>().isbn,
                onFound = { bookId ->
                    navController.navigate(BookDetailsRoute(bookId)) {
                        popUpTo<IsbnLookupRoute> { inclusive = true }
                    }
                },
                onSearchInstead = {
                    navController.popBackStack()
                    navController.navigateToTopLevel(TopLevelDestination.Search)
                },
                onBack = navController::navigateUp,
            )
        }
        composable<BookDetailsRoute> { entry ->
            BookDetailsScreen(
                bookId = entry.toRoute<BookDetailsRoute>().bookId,
                onBack = navController::navigateUp,
                onBookClick = openBook,
            )
        }
    }
}

fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavDestination?.isInHierarchy(routeClass: kotlin.reflect.KClass<*>): Boolean =
    this?.hierarchy?.any { it.hasRoute(routeClass) } == true
