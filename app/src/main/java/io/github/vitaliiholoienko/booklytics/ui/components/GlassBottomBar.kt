package io.github.vitaliiholoienko.booklytics.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import io.github.vitaliiholoienko.booklytics.R
import io.github.vitaliiholoienko.booklytics.navigation.TopLevelDestination
import io.github.vitaliiholoienko.booklytics.navigation.isInHierarchy

val BottomBarHeight = 72.dp

/**
 * Frosted-glass bottom bar: 2 tabs · raised scanner button · 2 tabs.
 *
 * The glass is real: content registered with `Modifier.hazeSource(hazeState)` (the NavHost)
 * is captured and blurred behind this bar, so covers scrolling underneath show through, softened.
 */
@Composable
fun GlassBottomBar(
    currentDestination: NavDestination?,
    hazeState: HazeState,
    onTabSelected: (TopLevelDestination) -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hairline = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style = HazeMaterials.thin(MaterialTheme.colorScheme.surfaceContainerLow),
                )
                .drawBehind { drawLine(hairline, Offset.Zero, Offset(size.width, 0f), strokeWidth = 1.dp.toPx()) }
                // The blur goes UNDER the system navigation bar too, then the content is padded up.
                .navigationBarsPadding()
                .height(BottomBarHeight)
                // selectableGroup + selectable(role = Tab): TalkBack says "Home, tab, 1 of 4, selected".
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val tabs = TopLevelDestination.entries
            tabs.take(2).forEach { BarTab(it, currentDestination.isInHierarchy(it.routeClass), onTabSelected) }
            Spacer(Modifier.weight(1f)) // slot under the scanner button
            tabs.drop(2).forEach { BarTab(it, currentDestination.isInHierarchy(it.routeClass), onTabSelected) }
        }
        ScanButton(
            onClick = onScanClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp),
        )
    }
}

@Composable
private fun RowScope.BarTab(
    destination: TopLevelDestination,
    selected: Boolean,
    onTabSelected: (TopLevelDestination) -> Unit,
) {
    val color by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tab-color",
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(selected = selected, role = Role.Tab, onClick = { onTabSelected(destination) }),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
            contentDescription = null, // the label below is the accessible name
            tint = color,
        )
        Text(stringResource(destination.labelRes), style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun ScanButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(58.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 8.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.QrCodeScanner,
                contentDescription = stringResource(R.string.cd_scan_isbn),
                modifier = Modifier.size(28.dp),
            )
        }
    }
}
