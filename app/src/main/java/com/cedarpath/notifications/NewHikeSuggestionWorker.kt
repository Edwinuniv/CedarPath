package com.cedarpath.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cedarpath.data.AppDatabase
import com.cedarpath.data.SettingsRepository
import com.cedarpath.data.dataStore
import com.cedarpath.data.TripRepository
import com.cedarpath.data.suggestedTrails
import kotlinx.coroutines.flow.first

// Runs once a week. When the hiker has no upcoming trip, it suggests one of the suggested trails,
// for example: "No hike planned yet" - "How about Barouk to Maasser el Chouf this weekend?"
class NewHikeSuggestionWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // The hiker turned this reminder off in the Settings screen.
        val settings = SettingsRepository(applicationContext.dataStore).reminderSettings.first()
        if (!settings.newHike) return Result.success()

        val db = AppDatabase.getDatabase(applicationContext)
        val upcomingTrips = TripRepository(db.tripDao()).upcomingTrips.first()
        // A hike is already planned: no need to suggest one.
        if (upcomingTrips.isNotEmpty()) return Result.success()

        val trail = suggestedTrails.random() // a different idea each week
        showNotification(
            context = applicationContext,
            channelId = CHANNEL_SUGGESTIONS,
            notificationId = NOTIFICATION_ID_NEW_HIKE,
            title = "No hike planned yet",
            text = "How about ${trail.name} this weekend?"
        )
        return Result.success()
    }
}
