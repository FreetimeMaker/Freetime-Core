package com.freetime.design

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Stable, non-localized [id]; labels and decorative icon slots are host-owned.
 */
data class DesignNavigationDestination(
    val id: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

enum class DesignNavigationType {
    BottomBar,
    Rail,
    Drawer,
}

fun designNavigationType(windowWidth: Dp): DesignNavigationType {
    require(windowWidth.value.isFinite() && windowWidth >= 0.dp) {
        "A finite non-negative window width is required"
    }
    return when {
        windowWidth < 600.dp -> DesignNavigationType.BottomBar
        windowWidth < 840.dp -> DesignNavigationType.Rail
        else -> DesignNavigationType.Drawer
    }
}

/**
 * Null means no selection; a removed destination never silently selects a
 * different one.
 */
fun designNavigationSelectedIndex(
    destinationIds: List<String>,
    selectedId: String?,
): Int {
    require(
        destinationIds.all { it.isNotBlank() } &&
            destinationIds.distinct().size == destinationIds.size,
    ) {
        "Destination IDs must be non-blank and unique"
    }
    return destinationIds.indexOf(selectedId)
}

/**
 * Pass the full window width, not the width remaining after a rail/drawer.
 * Content stays at one composition location across resizes. The host owns
 * routing, selection, system/IME insets and content scrolling; no navigation
 * library is needed.
 */
@Composable
fun DesignAdaptiveNavigation(
    destinations: List<DesignNavigationDestination>,
    selectedId: String?,
    onDestinationSelected: (String) -> Unit,
    windowWidth: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val type = designNavigationType(windowWidth)
    val selectedIndex =
        designNavigationSelectedIndex(destinations.map { it.id }, selectedId)
    Column(modifier) {
        Row(Modifier.weight(1f)) {
            if (
                destinations.isNotEmpty() && type == DesignNavigationType.Rail
            ) {
                NavigationRail(windowInsets = WindowInsets(0, 0, 0, 0)) {
                    Column(
                        Modifier.weight(1f)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        destinations.forEachIndexed { index, destination ->
                            key(destination.id) {
                                NavigationRailItem(
                                    selected = index == selectedIndex,
                                    onClick = {
                                        onDestinationSelected(destination.id)
                                    },
                                    icon = destination.icon,
                                    label = { Text(destination.label) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (
                destinations.isNotEmpty() && type == DesignNavigationType.Drawer
            ) {
                PermanentDrawerSheet(
                    modifier = Modifier.width(280.dp),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                ) {
                    Column(
                        Modifier.verticalScroll(rememberScrollState())
                            .padding(12.dp),
                    ) {
                        destinations.forEachIndexed { index, destination ->
                            key(destination.id) {
                                NavigationDrawerItem(
                                    label = { Text(destination.label) },
                                    selected = index == selectedIndex,
                                    onClick = {
                                        onDestinationSelected(destination.id)
                                    },
                                    icon = destination.icon,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
            }
            Box(Modifier.weight(1f).fillMaxHeight()) { content() }
        }
        if (
            destinations.isNotEmpty() && type == DesignNavigationType.BottomBar
        ) {
            if (LocalFloatingBottomNavigationGlassEnabled.current) {
                FloatingBottomNavigationBar(
                    items =
                        destinations.map {
                            FloatingBottomNavigationItem(it.label, it.icon)
                        },
                    selectedItemIndex = selectedIndex,
                    onItemSelected = { index ->
                        onDestinationSelected(destinations[index].id)
                    },
                )
            } else {
                NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                    destinations.forEachIndexed { index, destination ->
                        key(destination.id) {
                            NavigationBarItem(
                                selected = index == selectedIndex,
                                onClick = {
                                    onDestinationSelected(destination.id)
                                },
                                icon = destination.icon,
                                label = { Text(destination.label) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
