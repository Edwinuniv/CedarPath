package com.cedarpath.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cedarpath.data.AppDatabase
import com.cedarpath.data.SettingsRepository
import com.cedarpath.data.dataStore
import com.cedarpath.data.TripRepository
import kotlinx.coroutines.flow.first

// Runs on the evening of the trip day. If the trip is not marked done yet, it asks the hiker
// to mark it done and to write the trail journal while they still remember the hike.
class JournalReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // The hiker turned this reminder off in the Settings screen.
        val settings = SettingsRepository(applicationContext.dataStore).reminderSettings.first()
        if (!settings.journal) return Result.success()

        val tripId = inputData.getInt(KEY_TRIP_ID, -1)
        val db = AppDatabase.getDatabase(applicationContext)
        val trip = TripRepository(db.tripDao()).tripById(tripId).first()
        // Deleted, or already marked done: the hiker does not need the reminder.
        if (trip == null || trip.isCompleted) return Result.success()

        showNotification(
            context = applicationContext,
            channelId = CHANNEL_TRIP_REMINDERS,
            notificationId = tripNotificationId(tripId, NOTIFICATION_JOURNAL),
            title = "How was ${trip.routeName}?",
            text = "Mark it done, rate it and write your notes.",
            tripId = tripId
        )
        return Result.success()
    }
}
