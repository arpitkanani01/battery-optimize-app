package com.example.batterycoach

import android.content.Context

/** Small preferences store. Nothing here is sensitive; it is kept on the device only. */
object Prefs {
    private const val FILE = "battery_coach_prefs"
    private const val KEY_ONBOARDED = "onboarded"
    private const val KEY_SAMPLING = "sampling_enabled"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun onboarded(context: Context): Boolean = prefs(context).getBoolean(KEY_ONBOARDED, false)

    fun setOnboarded(context: Context) =
        prefs(context).edit().putBoolean(KEY_ONBOARDED, true).apply()

    fun samplingEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SAMPLING, true)

    fun setSamplingEnabled(context: Context, enabled: Boolean) =
        prefs(context).edit().putBoolean(KEY_SAMPLING, enabled).apply()
}
