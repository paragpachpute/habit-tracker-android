package com.build.habit

import android.app.Application
import com.build.habit.notification.ReminderWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HabitFlowApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Schedule daily reminder notification at 10 PM
        ReminderWorker.schedule(this)
    }
}
