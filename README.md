# CedarPath

CedarPath is a hiking trip planner and trail journal for Android, written in Kotlin with Jetpack Compose.
Hikers plan their trips on a map of Lebanon, pack their bag with a checklist, see the weather of the trip day,
get reminders before and after the hike, and keep a journal of the trails they walked.

Android Development final project, topic 8: "Hiking Trip Planner and Trail Journal".
Team: Edwin Mouawad and Joe Boukaram.

**Download:** the installable APK is on the [Releases page](https://github.com/Edwinuniv/CedarPath/releases/latest)
(Android 8.0 or newer). See [How to run the app](#how-to-run-the-app) to build it yourself.

## Intended users

- **Hikers in Lebanon**, beginners or experienced, who go on day hikes in the mountains (Ehden, Bsharri, the Chouf...).
- People who want **one place** to plan a hike, check the weather of that day, pack the right things and get reminded,
  instead of a notes app, a weather app and a map app.
- Hikers who like to **remember their hikes**: rate them, write what they saw and find them again later.

## Team and contributions

| Member | Main contributions |
|---|---|
| **Edwin Mouawad** | Trip database (Room entity, DAO, repository), trip form with date and start time, trail on the map (suggested trails, drawn trails, walking path and time from the routing API), weather of the trip day (Open-Meteo API) with tips, Upcoming and Completed lists, edit and delete, trail journal (stars and notes), search, navigation, top and bottom bars, theme and app icon, README |
| **Joe Boukaram** | Trip detail screen and packing checklist (add, tick, rename, delete), essential items for every new trip, packing progress, suggested items from the difficulty and the weather, difficulty filter, hiking stats, sharing a trip plan, the four reminder notifications with WorkManager, the notification permission and the reminder settings (DataStore) |

Both members reviewed each other's pull requests. The work was done in many small branches and pull requests
(see the commit history and the closed pull requests).

| Upcoming trips | New trip | Trip detail | Checklist |
|---|---|---|---|
| <img src="docs/screenshots/01-upcoming-trips.png" width="200"> | <img src="docs/screenshots/02-new-trip.png" width="200"> | <img src="docs/screenshots/03-trip-detail.png" width="200"> | <img src="docs/screenshots/04-checklist.png" width="200"> |

| Completed trips | Trail journal | Reminder settings | Notifications |
|---|---|---|---|
| <img src="docs/screenshots/05-completed-trips.png" width="200"> | <img src="docs/screenshots/06-trail-journal.png" width="200"> | <img src="docs/screenshots/07-reminder-settings.png" width="200"> | <img src="docs/screenshots/08-notifications.png" width="200"> |

## Features

### Plan a trip (Edwin)

- **Trip form:** route name, date, start time and difficulty (Easy, Medium or Hard).
  The date is chosen with a calendar and the time with a clock (AM or PM), and a trip cannot start in the past.
- **Trail on the map:** choose one of six suggested Lebanese trails (for example Ehden to Horsh Ehden Reserve),
  or tap a start and an end on the map to draw your own trail.
  The app finds the real walking path, its distance and the walking time at a hiking pace of 4 km/h.
- **Weather of the trip day:** the forecast at the start of the trail (sky, temperatures, chance of rain, wind),
  on its own card at the top of the trip, with a tip that fits it (for example "Snow on the trail: wear waterproof boots
  and warm clothes." or "A cool day: bring a jacket.").
- **Edit and delete** an upcoming trip. A completed trip can no longer be edited.
- **Upcoming and Completed lists**, switched with the bottom bar. Trips are sorted by date and start time.
- **Trail journal:** mark a trip as done, give it 1 to 5 stars and write notes about the hike.
- **Search** the completed trips by name or by words in the journal notes.

### Pack and get reminded (Joe)

- **Packing checklist** for each trip: add, tick, rename and delete items.
  Six essential items (water, first-aid kit, ...) are added automatically to every new trip.
- **Packing progress:** "2 / 7 packed" on each trip, with a progress bar on the detail screen.
- **Suggested items** that fit the difficulty and the weather of the trip (a rain jacket when rain is expected, ...).
- **Filter** the upcoming and completed trips by difficulty.
- **Hiking stats** on the Completed screen: number of hikes, kilometres walked, walking time and average stars.
- **Share a trip plan** with friends through any app (messages, email, ...).
- **Reminder notifications**, sent even when the app is closed:
  - the day before a trip, with the number of items still to pack;
  - the weather forecast the evening before the trip;
  - on the evening of the trip day, a reminder to write the journal;
  - once a week, a suggestion to plan a new hike when none is planned.

  Tapping a notification opens the trip. Each reminder can be turned off in the Settings screen.

## How it is built

- **Architecture:** MVVM. Each screen gets its data from a ViewModel, which reads it from a repository.
  The screens only show the state and send the user's actions to the ViewModel.

  ```
  Compose screen  ->  ViewModel (StateFlow)  ->  Repository  ->  DAO / API  ->  Room database / server
  ```

- **UI:** Jetpack Compose with Material 3 and a forest green theme (`ui/`).
- **Navigation:** Navigation Compose with the routes `trips`, `completed`, `settings`, `trip-form`,
  `trip/{tripId}` and `trip-edit/{tripId}` (`ui/AppNavHost.kt`).
- **Local storage:** Room with two tables, `trips` and `checklist_items`, linked by `tripId` (`data/`).
  The reminder settings are saved with DataStore (`data/SettingsRepository.kt`).
- **Asynchronous work:** coroutines in the ViewModels (`viewModelScope`), Room and Retrofit `suspend` functions,
  and `Flow`/`StateFlow` so the screens update as soon as the data changes.
- **Network:** Retrofit with Gson (`data/remote/`) calls two free APIs that need no key:
  - [Open-Meteo](https://open-meteo.com/) for the weather forecast;
  - the OpenStreetMap routing server (OSRM, foot profile) for the walking path between two points.

  Loading and error states are shown on the screen, with a Retry button.
- **Map:** osmdroid shows the OpenStreetMap map, the trail and its start and end (`ui/map/`).
- **Background work:** WorkManager plans one reminder job per trip and the weekly suggestion
  (`notifications/ReminderScheduler.kt`). Each job is a `CoroutineWorker` that reads the trip from Room
  and shows a notification on its own channel (`notifications/`).

### Packages

| Package | Contents |
|---|---|
| `data` | Room entities, DAOs, the database and the repositories |
| `data/remote` | Retrofit interfaces and the DTOs of the weather and routing APIs |
| `notifications` | Notification channels, the reminder workers and the scheduler |
| `ui/trips` | Trip form, Upcoming and Completed lists, journal, filter and stats |
| `ui/detail` | Trip detail screen and checklist |
| `ui/map` | Map with the trail |
| `ui/weather` | Weather card, its ViewModel and the weather tips |
| `ui/settings` | Reminder settings screen |
| `ui/theme` | Colors, theme and typography |

## How to run the app

1. Install [Android Studio](https://developer.android.com/studio) (a recent version).
2. Clone the repository:
   ```
   git clone https://github.com/Edwinuniv/CedarPath.git
   ```
3. Open the `CedarPath` folder in Android Studio and wait for the Gradle sync to finish.
   The project needs **JDK 17 or 21** for Gradle
   (Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK).
4. Connect an Android phone with USB debugging turned on, or start an emulator (Android 8.0 / API 26 or newer).
   The phone needs internet for the map, the trails and the weather.
5. Press **Run** (the green play button) to install and open CedarPath.
   On Android 13 and newer, allow notifications when the app asks, to get the reminders.

From the command line you can also build the app with:
```
./gradlew :app:assembleDebug
```

If an older test version of the app was installed and it crashes on start, uninstall it first
(the database tables changed during development).

## Try it

1. Tap **Add trip** and choose a suggested trail, for example **Ehden to Horsh Ehden Reserve**.
   The trail, its distance and the walking time appear on the map.
2. Choose a date and a start time (for example 7:00 AM), then tap **Save trip**.
3. Tap **Open** on the trip: you see the weather of the trip day with a tip, the trail and the checklist.
   Tick some items and add a suggested one.
4. Go back and tap **Done** on the trip. Open the **Completed** tab, open the trip,
   give it stars and write how the hike was.
5. Open the settings (gear icon) to choose which reminders you get.

## Known limitations

- **Internet is needed** to load a new trail, the weather and the map pictures. A saved trail is drawn again from the
  phone, but the map behind it still needs internet.
- **The weather forecast only goes about 15 days ahead** (Open-Meteo). For a trip further away, the app says from which
  date the forecast will be available. The weather is taken at the start of the trail only.
- **The walking time is an estimate** at a hiking pace of 4 km/h. It does not count climbs and descents.
- **Six suggested trails, all in Lebanon.** A trail drawn by the user follows the paths known by OpenStreetMap, which
  may not include every mountain trail.
- **Reminder times are approximate.** Android may delay background work (WorkManager) to save battery, so a reminder
  can arrive a few minutes late.
- **No account, sync or backup.** Trips are saved only on the phone. A new database version during development
  resets the saved trips.
- **English only**, and no live GPS tracking during the hike (outside the project brief).

## Future improvements

- An elevation profile of the trail and a walking time that counts the climbs.
- Offline maps, so the trail can be seen in the mountains without internet.
- More suggested trails, with a short description and photos of each trail.
- The weather of several points along a long trail, not only its start.
- Export or back up the trail journal, and an Arabic and French version of the app.

## How to extend the app

- **A new screen:** add a ViewModel and a repository function for its data, then a `composable(...)` route
  in `ui/AppNavHost.kt`.
- **A new trip field:** add it to `Trip` and raise the database version in `AppDatabase`.
- **A new suggested trail:** add it to the list in `data/SuggestedTrail.kt`.
- **A new reminder:** write a `CoroutineWorker` in `notifications/`, plan it in `ReminderScheduler`
  and add its switch to the settings.
