package com.cedarpath.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable

// The title shown in the top bar for each route.
fun screenTitle(route: String?): String = when (route) {
    "trips" -> "Upcoming trips"
    "completed" -> "Completed trips"
    "trip-form" -> "New trip"
    "trip/{tripId}" -> "Trip"
    "trip-edit/{tripId}" -> "Edit trip"
    "settings" -> "Reminders"
    else -> "CedarPath"
}

// The bar at the top of every screen, in forest green, with the screen title.
// On the screens opened from a list it also has a back arrow (onBack).
// On the two lists it has a settings button to choose the reminders (onOpenSettings).
// TopAppBar is still marked "experimental" in Material3, so we must write @OptIn to use it.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(currentRoute: String?, onBack: () -> Unit, onOpenSettings: () -> Unit) {
    // The two lists are the start of the app: there is nothing to go back to.
    val showBack = currentRoute != "trips" && currentRoute != "completed"
    TopAppBar(
        title = { Text(screenTitle(currentRoute)) },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = {
            if (!showBack) {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Reminder settings")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}
