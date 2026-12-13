package com.example.batterycoach.domain

/**
 * Decides which apps get a flag. Thresholds are constants so they can be tuned
 * in one place and covered by unit tests.
 */
object FlagEngine {

    /** Apps used at least this long are "heavy". */
    const val HEAVY_MILLIS: Long = 60L * 60 * 1000          // 1 hour

    /** Apps used this long get a HIGH severity flag, even without other signals. */
    const val VERY_HEAVY_MILLIS: Long = 2L * 60 * 60 * 1000 // 2 hours

    /** At or below this many opens, a heavy app counts as "rarely opened". */
    const val FEW_OPENS: Int = 2

    /** Apps the system already restricted but that still ran today. */
    private val RESTRICTED_BUCKETS = setOf(
        StandbyBucket.RARE,
        StandbyBucket.RESTRICTED,
        StandbyBucket.NEVER,
    )

    /**
     * Returns the flags for one app. An empty list means no flag.
     * Several flags can apply; the UI shows the first, sorted by severity.
     */
    fun flagsFor(app: AppUsage): List<Flag> {
        val flags = mutableListOf<Flag>()

        if (app.foregroundMillis >= HEAVY_MILLIS && app.opens <= FEW_OPENS) {
            flags += Flag.HeavyButRarelyOpened(app.foregroundMillis, app.opens)
        }

        if (app.bucket != null && app.bucket in RESTRICTED_BUCKETS && app.foregroundMillis > 0) {
            flags += Flag.RestrictedBucket(app.bucket)
        }

        if (app.foregroundMillis >= VERY_HEAVY_MILLIS) {
            flags += Flag.HighUsage(app.foregroundMillis)
        }

        return flags.sortedByDescending { it.severity.ordinal }
    }

    /** Short human reason shown under the app name. */
    fun reason(flag: Flag): String = when (flag) {
        is Flag.HeavyButRarelyOpened ->
            "Used ${formatDuration(flag.foregroundMillis)} · opened ${flag.opens}×"
        is Flag.RestrictedBucket ->
            "Restricted by Android (${flag.bucket.name.lowercase().replace('_', ' ')}) but still running"
        is Flag.HighUsage ->
            "Heavy use: ${formatDuration(flag.foregroundMillis)}"
    }

    fun formatDuration(millis: Long): String {
        val totalMinutes = millis / 60_000
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return if (h > 0) "${h}h ${m.toString().padStart(2, '0')}m" else "${m}m"
    }
}
