package com.example.batterycoach.domain

/** Time window shown on the dashboard and battery log. */
enum class Range(val label: String, val millis: Long) {
    TODAY("Today", 24L * 60 * 60 * 1000),
    WEEK("7 days", 7L * 24 * 60 * 60 * 1000),
}

/** One app's usage over a [Range]. Times are foreground time (screen-time proxy). */
data class AppUsage(
    val packageName: String,
    val label: String,
    val foregroundMillis: Long,
    val opens: Int,
    /** Android standby bucket, mapped to our enum. Null when unknown. */
    val bucket: StandbyBucket?,
)

enum class StandbyBucket { ACTIVE, WORKING_SET, FREQUENT, RARE, RESTRICTED, NEVER }

/** Why an app is flagged. Each has a short, plain-language reason for the UI. */
sealed interface Flag {
    val severity: Severity

    /** Used a lot of time but opened only a few times: may be a background drain. */
    data class HeavyButRarelyOpened(val foregroundMillis: Long, val opens: Int) : Flag {
        override val severity = Severity.WARNING
    }

    /** The system has put the app in a restricted standby bucket but it still ran. */
    data class RestrictedBucket(val bucket: StandbyBucket) : Flag {
        override val severity = Severity.WARNING
    }

    /** Very high foreground time today. Not a problem by itself; shown in ember. */
    data class HighUsage(val foregroundMillis: Long) : Flag {
        override val severity = Severity.HIGH
    }
}

enum class Severity { WARNING, HIGH }

/** A battery reading. [tempTenthsC] is the raw BatteryManager value (tenths of a degree). */
data class BatterySample(
    val timestamp: Long,
    val level: Int,
    val charging: Boolean,
    val tempTenthsC: Int,
)

/** Result of [com.example.batterycoach.domain.DrainCalculator]. */
data class DrainStats(
    /** Average %/hour lost while unplugged, or null if there is not enough data. */
    val percentPerHour: Double?,
    /** Number of unplugged intervals that contributed. */
    val intervals: Int,
)
