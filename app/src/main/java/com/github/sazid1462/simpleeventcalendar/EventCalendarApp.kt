package com.github.sazid1462.simpleeventcalendar

import android.app.Application
import com.github.sazid1462.simpleeventcalendar.database.EventRoomDatabase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser


/**
 * Android Application class. Used for accessing singletons.
 */
class EventCalendarApp : Application() {

    val mAppExecutors by lazy { AppExecutors() }
    
    val database: EventRoomDatabase
        get() = EventRoomDatabase.getInstance(this, mAppExecutors)

    val repository: EventRepository by lazy {
        EventRepository.getInstance(database, mAppExecutors, this)
    }

    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            // Already initialized or failed
        }
        mAppExecutors // Force initialization
    }

    var user: FirebaseUser? = null
}