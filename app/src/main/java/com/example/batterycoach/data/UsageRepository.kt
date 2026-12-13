package com.example.batterycoach.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Process
import com.example.batterycoach.domain.AppUsage
import com.example.batterycoach.domain.Range
import com.example.batterycoach.domain.StandbyBucket

/**
 * Reads per-app usage from UsageStatsManager.
 *
 * Note on standby buckets: UsageStatsManager.getAppStandbyBucket() only reports the
 * calling app's own bucket. To see the bucket of other apps we read
 * STANDBY_BUCKET_CHANGED events from queryEvents(), which carry the bucket per package.
 */
class UsageRepository(private val context: Context) {

    companion object {
        /** STANDBY_BUCKET_NEVER is hidden in the public SDK; the platform value is 50. */
        private const val NEVER_BUCKET = 50
    }

    private val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val pm = context.packageManager

    /** True when the user has granted Usage access (PACKAGE_USAGE_STATS). */
    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /**
     * Apps sorted by foreground time for [range]. Excludes this app and system UI.
     * Returns an empty list when access is not granted.
     */
    fun topApps(range: Range, now: Long = System.currentTimeMillis()): List<AppUsage> {
        if (!hasUsageAccess()) return emptyList()

        val start = now - range.millis
        val totals = usm.queryAndAggregateUsageStats(start, now)
        val opens = countOpens(start, now)
        val buckets = latestBuckets(start, now)

        return totals.values
            .filter { it.totalTimeInForeground > 0 }
            .filter { it.packageName != context.packageName && !isSystemUi(it.packageName) }
            .map { stats ->
                AppUsage(
                    packageName = stats.packageName,
                    label = labelFor(stats.packageName),
                    foregroundMillis = stats.totalTimeInForeground,
                    opens = opens[stats.packageName] ?: 0,
                    bucket = buckets[stats.packageName],
                )
            }
            .sortedByDescending { it.foregroundMillis }
    }

    private fun countOpens(start: Long, end: Long): Map<String, Int> {
        val counts = HashMap<String, Int>()
        val events = usm.queryEvents(start, end)
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                counts[event.packageName] = (counts[event.packageName] ?: 0) + 1
            }
        }
        return counts
    }

    private fun latestBuckets(start: Long, end: Long): Map<String, StandbyBucket> {
        val result = HashMap<String, StandbyBucket>()
        val events = usm.queryEvents(start, end)
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.STANDBY_BUCKET_CHANGED) {
                mapBucket(event.appStandbyBucket)?.let { result[event.packageName] = it }
            }
        }
        return result
    }

    private fun mapBucket(raw: Int): StandbyBucket? = when (raw) {
        UsageStatsManager.STANDBY_BUCKET_ACTIVE -> StandbyBucket.ACTIVE
        UsageStatsManager.STANDBY_BUCKET_WORKING_SET -> StandbyBucket.WORKING_SET
        UsageStatsManager.STANDBY_BUCKET_FREQUENT -> StandbyBucket.FREQUENT
        UsageStatsManager.STANDBY_BUCKET_RARE -> StandbyBucket.RARE
        UsageStatsManager.STANDBY_BUCKET_RESTRICTED -> StandbyBucket.RESTRICTED
        NEVER_BUCKET -> StandbyBucket.NEVER
        else -> null
    }

    private fun isSystemUi(pkg: String): Boolean =
        pkg == "com.android.systemui" || pkg == "android" || pkg.startsWith("com.android.launcher")

    private fun labelFor(pkg: String): String = try {
        val info = pm.getApplicationInfo(pkg, 0)
        pm.getApplicationLabel(info).toString()
    } catch (_: Exception) {
        pkg.substringAfterLast('.')
    }

    fun iconFor(pkg: String) = try {
        pm.getApplicationIcon(pkg)
    } catch (_: Exception) {
        null
    }

    /** Helper for the app-info deep link used by the "Fix" button. */
    fun isUserApp(pkg: String): Boolean = try {
        val info = pm.getApplicationInfo(pkg, 0)
        info.flags and ApplicationInfo.FLAG_SYSTEM == 0
    } catch (_: Exception) {
        false
    }
}
