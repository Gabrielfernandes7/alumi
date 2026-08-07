package com.project.alumi.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Composable
fun AlumiNavigationBar(
    currentRoute: String?,
    onDestinationSelected: (AlumiDestination) -> Unit
) {
    val destinations = listOf(
        AlumiDestination.Library,
        AlumiDestination.Settings,
        AlumiDestination.About
    )
    NavigationBar {
        destinations.forEach { destination ->
            val icon = when (destination) {
                AlumiDestination.Library -> Icons.Outlined.LocalLibrary
                AlumiDestination.Settings -> Icons.Outlined.Settings
                AlumiDestination.About -> Icons.Outlined.Info
                else -> Icons.Outlined.Info
            }
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onDestinationSelected(destination) },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(destination.label) },
                modifier = Modifier.semantics {
                    contentDescription = destination.label
                }
            )
        }
    }
}
