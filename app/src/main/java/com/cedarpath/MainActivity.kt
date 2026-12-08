package com.cedarpath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.cedarpath.data.AppDatabase
import com.cedarpath.data.ChecklistRepository
import com.cedarpath.data.TrailRepository
import com.cedarpath.data.TripRepository
import com.cedarpath.data.WeatherRepository
import com.cedarpath.data.remote.RoutingNetwork
import com.cedarpath.data.remote.WeatherNetwork
import com.cedarpath.ui.AppBottomBar
import com.cedarpath.ui.AppNavHost
import com.cedarpath.ui.AppTopBar
import com.cedarpath.ui.theme.CedarPathTheme
import com.cedarpath.ui.trips.TripListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Build the database, then the repositories and ViewModel that use it.
        // When the tables change (a new database version), the old database is deleted and made again.
        // Simple while the app is in development; the old test trips are lost.
        val db = Room.databaseBuilder(this, AppDatabase::class.java, "cedarpath.db")
            .fallbackToDestructiveMigration()
            .build()
        val tripRepository = TripRepository(db.tripDao())
        val checklistRepository = ChecklistRepository(db.checklistItemDao())
        val trailRepository = TrailRepository(RoutingNetwork.api)
        val weatherRepository = WeatherRepository(WeatherNetwork.api)
        val viewModel = TripListViewModel(tripRepository, checklistRepository)

        setContent {
            CedarPathTheme {
                CedarPathApp(
                    viewModel = viewModel,
                    tripRepository = tripRepository,
                    checklistRepository = checklistRepository,
                    trailRepository = trailRepository,
                    weatherRepository = weatherRepository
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
    weatherRepository: WeatherRepository
) {
    val navController = rememberNavController()
    // The route of the screen shown now. It changes at every navigation, so the bar is redrawn.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                currentRoute = currentRoute,
                onBack = { navController.popBackStack() }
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
            modifier = Modifier.padding(innerPadding)
        )
    }
}
