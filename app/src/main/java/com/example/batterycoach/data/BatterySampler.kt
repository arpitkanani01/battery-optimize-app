package com.example.batterycoach.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.batterycoach.domain.BatterySample
import java.util.concurrent.TimeUnit

/**
 * Records one battery sample every 15 minutes (PRD F5, WorkManager minimum interval).
 * Uses no foreground service, so there is no persistent notification.
 */
class BatterySamplerWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = BatteryDatabase.create(applicationContext)
        return try {
            val sample = readSample(applicationContext)
            db.batterySampleDao().insert(BatterySampleEntity.from(sample))

            // Keep only the last 7 days.
            val cutoff = sample.timestamp - SEVEN_DAYS_MILLIS
            db.batterySampleDao().deleteOlderThan(cutoff)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        } finally {
            db.close()
        }
    }

    companion object {
        private const val UNIQUE_NAME = "battery-sampler"
        private const val SEVEN_DAYS_MILLIS = 7L * 24 * 60 * 60 * 1000

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<BatterySamplerWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
        }

        /** Reads level, charging state and temperature from the sticky battery broadcast. */
        fun readSample(context: Context, now: Long = System.currentTimeMillis()): BatterySample {
            val intent: Intent? = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            )
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val temp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0

            val percent = if (level >= 0 && scale > 0) level * 100 / scale else -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

            return BatterySample(
                timestamp = now,
                level = percent,
                charging = charging,
                tempTenthsC = temp,
            )
        }
    }
}
