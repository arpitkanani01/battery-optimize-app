package com.example.batterycoach.data

import android.content.Context
import android.content.Intent
import android.provider.Settings

/** One battery-saving setting shown in the checklist (PRD F6). */
data class ChecklistItem(
    val id: String,
    val title: String,
    val currentValue: String,
    val isOk: Boolean,
    /** Intent that opens the matching settings page. Null when there is nothing to open. */
    val fixIntent: () -> Intent?,
    /** True when the app can change the value itself (needs WRITE_SETTINGS). */
    val canChangeDirectly: Boolean = false,
)

/**
 * Reads current values from Settings and builds the checklist.
 * Each item's "Fix" opens the closest settings page. Direct changes (timeout) are
 * left for a later milestone because they need the WRITE_SETTINGS special access.
 */
object ChecklistItems {

    fun build(context: Context): List<ChecklistItem> {
        val resolver = context.contentResolver

        val timeoutMs = Settings.System.getInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, 30_000)
        val brightnessAuto = Settings.System.getInt(
            resolver, Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
        ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        val lowPower = Settings.Global.getInt(resolver, "low_power", 0) == 1
        val locationMode = Settings.Secure.getInt(resolver, Settings.Secure.LOCATION_MODE, 0)

        return listOf(
            ChecklistItem(
                id = "brightness",
                title = "Brightness",
                currentValue = if (brightnessAuto) "Auto" else "Manual",
                isOk = brightnessAuto,
                fixIntent = { Intent(Settings.ACTION_DISPLAY_SETTINGS) },
            ),
            ChecklistItem(
                id = "timeout",
                title = "Screen timeout",
                currentValue = "${timeoutMs / 1000} s · target 30 s or less",
                isOk = timeoutMs <= 30_000,
                fixIntent = { Intent(Settings.ACTION_DISPLAY_SETTINGS) },
            ),
            ChecklistItem(
                id = "location",
                title = "Location",
                currentValue = if (locationMode == 0) "Off" else "On",
                isOk = locationMode == 0 || locationMode == 2, // battery saving mode
                fixIntent = { Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS) },
            ),
            ChecklistItem(
                id = "scanning",
                title = "Wi-Fi and Bluetooth scanning",
                currentValue = "Open scanning settings",
                isOk = false,
                fixIntent = { Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS) },
            ),
            ChecklistItem(
                id = "battery_saver",
                title = "Battery Saver",
                currentValue = if (lowPower) "On" else "Off",
                isOk = lowPower,
                fixIntent = { Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS) },
            ),
        )
    }
}
