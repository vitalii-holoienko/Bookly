package io.github.vitaliiholoienko.booklytics.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.vitaliiholoienko.booklytics.R
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

// Type-safe routes (Navigation 2.8+). A route is a @Serializable class/object instead of a
// string like "book/{id}". Arguments become constructor properties, so a typo or a wrong
// argument type is a compile error, not a crash at runtime.

@Serializable data object HomeRoute
@Serializable data object SearchRoute
@Serializable data object LibraryRoute
@Serializable data object ProfileRoute
@Serializable data object ScannerRoute
// Next step: @Serializable data class BookDetailsRoute(val bookId: String)

/** The four tabs of the bottom bar. The scanner is a separate action, not a tab. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    @StringRes val labelRes: Int,
) {
    Home(HomeRoute, HomeRoute::class, Icons.Rounded.Home, Icons.Outlined.Home, R.string.nav_home),
    Search(SearchRoute, SearchRoute::class, Icons.Rounded.Search, Icons.Outlined.Search, R.string.nav_search),
    Library(LibraryRoute, LibraryRoute::class, Icons.Rounded.CollectionsBookmark, Icons.Outlined.CollectionsBookmark, R.string.nav_library),
    Profile(ProfileRoute, ProfileRoute::class, Icons.Rounded.Person, Icons.Outlined.Person, R.string.nav_profile),
}
