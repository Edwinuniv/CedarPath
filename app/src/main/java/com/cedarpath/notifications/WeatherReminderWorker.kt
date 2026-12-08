package com.cedarpath.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cedarpath.data.AppDatabase
import com.cedarpath.data.SettingsRepository
import com.cedarpath.data.dataStore
import com.cedarpath.data.TripRepository
import com.cedarpath.data.WeatherRepository
import com.cedarpath.data.remote.WeatherNetwork
import com.cedarpath.data.textToPath
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException

// Runs the evening before a trip, only with internet (network constraint).
// It loads the forecast of the trip day from Open-Meteo and sends it, for example:
// "Tomorrow at Qadisha Valley" - "Rain, 8 to 14°C"
class WeatherReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // The hiker turned this reminder off in the Settings screen.
        val settings = SettingsRepository(applicationContext.dataStore).reminderSettings.first()
        if (!settings.weather) return Result.success()

        val tripId = inputData.getInt(KEY_TRIP_ID, -1)
        val db = AppDatabase.getDatabase(applicationContext)
        val trip = TripRepository(db.tripDao()).tripById(tripId).first()
        if (trip == null || trip.isCompleted) return Result.success()
        // The weather is taken at the start of the trail. No trail: no place for the weather.
        val start = textToPath(trip.path).firstOrNull() ?: return Result.success()

        return try {
            val forecast = WeatherRepository(WeatherNetwork.api).getForecast(start.lat, start.lon, trip.date)
            val min = forecast.minTemperature?.let { "%.0f".format(it) } ?: "?"
            val max = forecast.maxTemperature?.let { "%.0f".format(it) } ?: "?"
            showNotification(
                context = applicationContext,
                channelId = CHANNEL_WEATHER,
                notificationId = tripNotificationId(tripId, NOTIFICATION_WEATHER),
                title = "Tomorrow at ${trip.routeName}",
                text = "${forecast.description}, $min to $max°C",
                tripId = tripId
            )
            Result.success()
        } catch (error: IOException) {
            // No internet or a timeout: it may work later, so WorkManager tries again.
            Result.retry()
        } catch (error: HttpException) {
            // The weather server is down for now: try again later too.
            Result.retry()
        } catch (error: IllegalStateException) {
            // No forecast for this day: trying again will not help.
            Result.failure()
        }
    }
}
