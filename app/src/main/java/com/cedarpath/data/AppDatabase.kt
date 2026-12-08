package com.cedarpath.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// The Room database of the app. It lists every table (entity) it contains.
@Database(entities = [Trip::class, ChecklistItem::class], version = 4)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun checklistItemDao(): ChecklistItemDao

    companion object {
        // The one database of the app. The screens and the background workers share it.
        @Volatile
        private var instance: AppDatabase? = null

        // Builds the database the first time, then always gives back the same one.
        fun getDatabase(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "cedarpath.db")
                    // When the tables change (a new database version), the old database is deleted and made again.
                    // Simple while the app is in development; the old test trips are lost.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
