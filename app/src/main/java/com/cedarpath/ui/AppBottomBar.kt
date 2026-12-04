package com.cedarpath.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

// The bar at the bottom of the screen with two tabs: Upcoming and Completed.
// currentRoute says which tab is selected; onTabClick reports the route of the tapped tab.
@Composable
fun AppBottomBar(currentRoute: String?, onTabClick: (String) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == "trips",
            onClick = { onTabClick("trips") },
            icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
            label = { Text("Upcoming") }
        )
        NavigationBarItem(
            selected = currentRoute == "completed",
            onClick = { onTabClick("completed") },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null) },
            label = { Text("Completed") }
        )
    }
}
