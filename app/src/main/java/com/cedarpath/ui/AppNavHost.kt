package com.cedarpath.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.cedarpath.data.ChecklistRepository
import com.cedarpath.data.SettingsRepository
import com.cedarpath.data.TrailRepository
import com.cedarpath.data.TripRepository
import com.cedarpath.data.WeatherRepository
import com.cedarpath.data.savedTrail
import com.cedarpath.notifications.NotificationPermissionCard
import com.cedarpath.ui.detail.TripDetailScreen
import com.cedarpath.ui.detail.TripDetailViewModel
import com.cedarpath.ui.detail.shareTrip
import com.cedarpath.ui.settings.SettingsScreen
import com.cedarpath.ui.settings.SettingsViewModel
import com.cedarpath.ui.trips.CompletedTripsScreen
import com.cedarpath.ui.trips.TripFormScreen
import com.cedarpath.ui.trips.TripFormViewModel
import com.cedarpath.ui.trips.TripListScreen
import com.cedarpath.ui.trips.TripListViewModel
import com.cedarpath.ui.weather.TripWeatherViewModel
import com.cedarpath.ui.weather.WeatherUiState

// Maps each route to its screen. The list ("trips") opens first.
@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: TripListViewModel,
    tripRepository: TripRepository,
    checklistRepository: ChecklistRepository,
    trailRepository: TrailRepository,
    weatherRepository: WeatherRepository,
    settingsRepository: SettingsRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "trips",
        modifier = modifier
    ) {
        composable("trips") {
            val trips by viewModel.upcomingTrips.collectAsStateWithLifecycle()
            val packingCounts by viewModel.packingCounts.collectAsStateWithLifecycle()
            TripListScreen(
                trips = trips,
                packingCounts = packingCounts,
                onAddTrip = { navController.navigate("trip-form") },
                onOpenTrip = { tripId -> navController.navigate("trip/$tripId") },
                onCompleteTrip = { trip -> viewModel.completeTrip(trip) },
                topCard = { NotificationPermissionCard() }
            )
        }
        composable("completed") {
            val trips by viewModel.completedTrips.collectAsStateWithLifecycle()
            CompletedTripsScreen(
                trips = trips,
                onOpenTrip = { tripId -> navController.navigate("trip/$tripId") }
            )
        }
        // The reminder switches, opened from the settings button of the top bar.
        composable("settings") {
            val settingsViewModel = viewModel { SettingsViewModel(settingsRepository) }
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            SettingsScreen(
                settings = settings,
                onDayBeforeChange = { settingsViewModel.setDayBefore(it) },
                onWeatherChange = { settingsViewModel.setWeather(it) },
                onJournalChange = { settingsViewModel.setJournal(it) },
                onNewHikeChange = { settingsViewModel.setNewHike(it) }
            )
        }
        composable("trip-form") {
            // viewModel { }: the form ViewModel is kept by this screen's back stack entry, so it
            // survives a rotation (remember would lose the trail). Opening the form again makes a new one.
            val formViewModel = viewModel { TripFormViewModel(trailRepository) }
            val trailState by formViewModel.uiState.collectAsStateWithLifecycle()
            val chosenPoints by formViewModel.chosenPoints.collectAsStateWithLifecycle()
            TripFormScreen(
                trailState = trailState,
                chosenPoints = chosenPoints,
                onMapTap = { point -> formViewModel.onMapTap(point) },
                onChooseTrail = { trail -> formViewModel.chooseTrail(trail) },
                onClearTrail = { formViewModel.clearTrail() },
                onRetry = { formViewModel.loadPath() },
                onSave = { routeName, date, startTime, difficulty, trail ->
                    viewModel.addTrip(routeName, date, startTime, difficulty, trail)
                    navController.popBackStack()
                }
            )
        }
        // Detail of one trip. The trip id travels in the route, for example "trip/3".
        composable(
            route = "trip/{tripId}",
            arguments = listOf(navArgument("tripId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getInt("tripId") ?: 0
            // One ViewModel for this trip, kept while the screen is shown.
            val detailViewModel = remember(tripId) {
                TripDetailViewModel(tripId, tripRepository, checklistRepository)
            }
            val trip by detailViewModel.trip.collectAsStateWithLifecycle()
            val items by detailViewModel.items.collectAsStateWithLifecycle()
            // The weather has its own ViewModel, made once the trip is loaded from Room.
            // remember(date, path): after an edit that changes the date or the trail,
            // a new weather ViewModel is made, so the weather is loaded again.
            val currentTrip = trip
            val weatherViewModel = if (currentTrip != null) {
                remember(currentTrip.date, currentTrip.path) {
                    TripWeatherViewModel(currentTrip, weatherRepository)
                }
            } else {
                null
            }
            val weatherState = weatherViewModel?.uiState?.collectAsStateWithLifecycle()?.value
                ?: WeatherUiState.Loading
            // The context is needed to start the share sheet (another app's screen).
            val context = LocalContext.current
            TripDetailScreen(
                trip = trip,
                items = items,
                weatherState = weatherState,
                onToggleItem = { item -> detailViewModel.toggle(item) },
                onAddItem = { label -> detailViewModel.addItem(label) },
                onRenameItem = { item, label -> detailViewModel.renameItem(item, label) },
                onDeleteItem = { item -> detailViewModel.deleteItem(item) },
                onRetryWeather = { weatherViewModel?.loadWeather() },
                onEditTrip = { navController.navigate("trip-edit/$tripId") },
                onSaveJournal = { notes, rating ->
                    trip?.let { viewModel.saveJournal(it, notes, rating) }
                },
                onShareTrip = { trip?.let { shareTrip(context, it) } },
                onDeleteTrip = {
                    // trip is not null here: the Delete button is only shown with a trip.
                    trip?.let { viewModel.deleteTrip(it) }
                    navController.popBackStack() // back to the list the user came from
                }
            )
        }
        // Edit one trip: the same form, filled with the trip's values.
        composable(
            route = "trip-edit/{tripId}",
            arguments = listOf(navArgument("tripId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getInt("tripId") ?: 0
            val trip by remember(tripId) { tripRepository.tripById(tripId) }
                .collectAsStateWithLifecycle(initialValue = null)
            // The form is shown only once the trip is loaded, so it starts with the trip's values.
            // Completed trips are never edited (the detail screen has no Edit button for them).
            val tripToEdit = trip
            if (tripToEdit != null && !tripToEdit.isCompleted) {
                // Same as the new trip form: kept through a rotation.
                val formViewModel = viewModel {
                    TripFormViewModel(trailRepository, savedTrail = tripToEdit.savedTrail())
                }
                val trailState by formViewModel.uiState.collectAsStateWithLifecycle()
                val chosenPoints by formViewModel.chosenPoints.collectAsStateWithLifecycle()
                TripFormScreen(
                    trailState = trailState,
                    chosenPoints = chosenPoints,
                    onMapTap = { point -> formViewModel.onMapTap(point) },
                    onChooseTrail = { suggested -> formViewModel.chooseTrail(suggested) },
                    onClearTrail = { formViewModel.clearTrail() },
                    onRetry = { formViewModel.loadPath() },
                    onSave = { routeName, date, startTime, difficulty, trail ->
                        viewModel.updateTrip(tripToEdit, routeName, date, startTime, difficulty, trail)
                        navController.popBackStack() // back to the trip detail
                    },
                    initialRouteName = tripToEdit.routeName,
                    initialDate = tripToEdit.date,
                    initialStartTime = tripToEdit.startTime,
                    initialDifficulty = tripToEdit.difficulty
                )
            }
        }
    }
}
