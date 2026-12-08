package com.cedarpath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cedarpath.data.AppDatabase
import com.cedarpath.data.ChecklistRepository
import com.cedarpath.data.SettingsRepository
import com.cedarpath.data.TrailRepository
import com.cedarpath.data.TripRepository
import com.cedarpath.data.WeatherRepository
import com.cedarpath.data.dataStore
import com.cedarpath.data.remote.RoutingNetwork
import com.cedarpath.data.remote.WeatherNetwork
import com.cedarpath.notifications.EXTRA_TRIP_ID
import com.cedarpath.notifications.ReminderScheduler
import com.cedarpath.notifications.createNotificationChannels
import com.cedarpath.ui.AppBottomBar
import com.cedarpath.ui.AppNavHost
import com.cedarpath.ui.AppTopBar
import com.cedarpath.ui.theme.CedarPathTheme
import com.cedarpath.ui.trips.TripListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // The notification channels must exist before the first notification is sent.
        createNotificationChannels(this)

        // Get the database, then build the repositories and ViewModel that use it.
        val db = AppDatabase.getDatabase(this)
        val tripRepository = TripRepository(db.tripDao())
        val checklistRepository = ChecklistRepository(db.checklistItemDao())
        val trailRepository = TrailRepository(RoutingNetwork.api)
        val weatherRepository = WeatherRepository(WeatherNetwork.api)
        val settingsRepository = SettingsRepository(applicationContext.dataStore)
        val reminderScheduler = ReminderScheduler(applicationContext)
        reminderScheduler.scheduleWeeklySuggestion()
        val viewModel = TripListViewModel(tripRepository, checklistRepository, reminderScheduler)

        // When the app is opened from a trip notification, the intent carries the trip id.
        val tripIdFromNotification = intent.getIntExtra(EXTRA_TRIP_ID, -1).takeIf { it != -1 }

        setContent {
            CedarPathTheme {
                CedarPathApp(
                    openTripId = tripIdFromNotification,
                    viewModel = viewModel,
                    tripRepository = tripRepository,
                    checklistRepository = checklistRepository,
                    trailRepository = trailRepository,
                    weatherRepository = weatherRepository,
                    settingsRepository = settingsRepository
                )
            }
        }
    }
}

// The whole app: one NavController, the NavHost, the top bar with the screen title,
// and the bottom bar to switch between the lists.
@Composable
fun CedarPathApp(
    viewModel: TripListViewModel,
    tripRepository: TripRepository,
    checklistRepository: ChecklistRepository,
    trailRepository: TrailRepository,
    weatherRepository: WeatherRepository,
    settingsRepository: SettingsRepository,
    openTripId: Int? = null
) {
    val navController = rememberNavController()

    // Opened from a notification: go straight to that trip's detail, once.
    // rememberSaveable: after a rotation the trip is not opened a second time.
    var notificationTripOpened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(openTripId) {
        if (openTripId != null && !notificationTripOpened) {
            notificationTripOpened = true
            navController.navigate("trip/$openTripId")
        }
    }
    // The route of the screen shown now. It changes at every navigation, so the bar is redrawn.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                currentRoute = currentRoute,
                onBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate("settings") }
            )
        },
        bottomBar = {
            // The bar is only on the two lists, not on the form or the trip detail.
            if (currentRoute == "trips" || currentRoute == "completed") {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onTabClick = { route ->
                        navController.navigate(route) {
                            // Keep only "trips" under the tab, so Back from Completed goes to Upcoming
                            // and switching tabs many times does not pile up screens.
                            popUpTo("trips")
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            viewModel = viewModel,
            tripRepository = tripRepository,
            checklistRepository = checklistRepository,
            trailRepository = trailRepository,
            weatherRepository = weatherRepository,
            settingsRepository = settingsRepository,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
