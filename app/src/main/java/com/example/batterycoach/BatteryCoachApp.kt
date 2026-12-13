package com.example.batterycoach

import android.app.Application
import com.example.batterycoach.data.BatteryDatabase
import com.example.batterycoach.data.BatterySamplerWorker
import com.example.batterycoach.data.UsageRepository

class BatteryCoachApp : Application() {

    /** One database for the whole process. */
    val database: BatteryDatabase by lazy { BatteryDatabase.create(this) }

    val usage: UsageRepository by lazy { UsageRepository(this) }

    override fun onCreate() {
        super.onCreate()
        // Sampling runs by default; the user can switch it off in Settings.
        if (Prefs.samplingEnabled(this)) BatterySamplerWorker.schedule(this)
    }
}
