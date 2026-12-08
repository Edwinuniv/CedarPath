package com.cedarpath.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.cedarpath.data.Trip
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

// The day-before reminder is sent at 18:00, in time to pack the bag in the evening.
private val DAY_BEFORE_TIME: LocalTime = LocalTime.of(18, 0)

// The weather is sent at 19:00 the day before, so the hiker knows which clothes to pack.
private val WEATHER_TIME: LocalTime = LocalTime.of(19, 0)

// The journal reminder is sent at 20:00 on the trip day, once the hike is over.
private val JOURNAL_TIME: LocalTime = LocalTime.of(20, 0)

// How long to wait from now until a day and time. Zero when that moment has already passed,
// so a trip planned for tomorrow, saved late in the evening, still gets its reminder right away.
fun delayUntil(day: LocalDate, time: LocalTime): Duration {
    val delay = Duration.between(LocalDateTime.now(), LocalDateTime.of(day, time))
    return if (delay.isNegative) Duration.ZERO else delay
}

// Plans and cancels the background reminders of the trips with WorkManager.
// The ViewModel calls it; it does not know about screens.
class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    // One unique work name per trip and per reminder, so a trip never has two of the same reminder.
    private fun dayBeforeWorkName(tripId: Int) = "trip-reminder-$tripId"
    private fun journalWorkName(tripId: Int) = "journal-reminder-$tripId"
    private fun weatherWorkName(tripId: Int) = "weather-reminder-$tripId"

    // Called when a trip is saved or edited. REPLACE: after an edit of the date,
    // the old reminder is cancelled and a new one is planned for the new date.
    fun scheduleTripReminders(trip: Trip) {
        scheduleDayBefore(trip)
        scheduleWeather(trip)
        scheduleJournal(trip)
    }

    // The evening before: the forecast of the trip day. It needs internet,
    // so WorkManager waits for a connection before running it.
    private fun scheduleWeather(trip: Trip) {
        val tripDay = LocalDate.parse(trip.date)
        if (!tripDay.isAfter(LocalDate.now())) {
            workManager.cancelUniqueWork(weatherWorkName(trip.id))
            return
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<WeatherReminderWorker>()
            .setConstraints(constraints)
            .setInitialDelay(delayUntil(tripDay.minusDays(1), WEATHER_TIME))
            .setInputData(workDataOf(KEY_TRIP_ID to trip.id))
            .build()
        workManager.enqueueUniqueWork(weatherWorkName(trip.id), ExistingWorkPolicy.REPLACE, request)
    }

    private fun scheduleDayBefore(trip: Trip) {
        val tripDay = LocalDate.parse(trip.date)
        val today = LocalDate.now()
        if (!tripDay.isAfter(today)) {
            // A trip of today has no "day before" anymore.
            workManager.cancelUniqueWork(dayBeforeWorkName(trip.id))
            return
        }
        val request = OneTimeWorkRequestBuilder<TripReminderWorker>()
            .setInitialDelay(delayUntil(tripDay.minusDays(1), DAY_BEFORE_TIME))
            .setInputData(workDataOf(KEY_TRIP_ID to trip.id))
            .build()
        workManager.enqueueUniqueWork(dayBeforeWorkName(trip.id), ExistingWorkPolicy.REPLACE, request)
    }

    // On the evening of the trip day: "How was the hike?"
    private fun scheduleJournal(trip: Trip) {
        val tripDay = LocalDate.parse(trip.date)
        if (tripDay.isBefore(LocalDate.now())) {
            workManager.cancelUniqueWork(journalWorkName(trip.id))
            return
        }
        val request = OneTimeWorkRequestBuilder<JournalReminderWorker>()
            .setInitialDelay(delayUntil(tripDay, JOURNAL_TIME))
            .setInputData(workDataOf(KEY_TRIP_ID to trip.id))
            .build()
        workManager.enqueueUniqueWork(journalWorkName(trip.id), ExistingWorkPolicy.REPLACE, request)
    }

    // Called at every start of the app. KEEP: if the weekly job is already planned,
    // it is kept as it is, so it does not start over at each launch.
    fun scheduleWeeklySuggestion() {
        val request = PeriodicWorkRequestBuilder<NewHikeSuggestionWorker>(7, TimeUnit.DAYS).build()
        workManager.enqueueUniquePeriodicWork("new-hike-suggestion", ExistingPeriodicWorkPolicy.KEEP, request)
    }

    // Called when a trip is deleted or marked done: its reminders are not needed anymore.
    fun cancelTripReminders(tripId: Int) {
        workManager.cancelUniqueWork(dayBeforeWorkName(tripId))
        workManager.cancelUniqueWork(journalWorkName(tripId))
        workManager.cancelUniqueWork(weatherWorkName(tripId))
    }
}
