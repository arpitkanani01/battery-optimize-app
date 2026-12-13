package com.example.batterycoach.domain

/**
 * Average battery drain while unplugged, in percent per hour.
 *
 * Works on consecutive sample pairs. A pair counts only when:
 *  - both samples are unplugged (charging pauses the calculation),
 *  - the gap between them is at most [maxGapMillis] (a long gap usually means the phone was off),
 *  - the level did not go up (a rise means a charger was connected in between).
 */
object DrainCalculator {

    const val DEFAULT_MAX_GAP_MILLIS: Long = 60L * 60 * 1000

    fun compute(
        samples: List<BatterySample>,
        maxGapMillis: Long = DEFAULT_MAX_GAP_MILLIS,
    ): DrainStats {
        val ordered = samples.sortedBy { it.timestamp }
        var droppedPercent = 0.0
        var hours = 0.0
        var intervals = 0

        for (i in 1 until ordered.size) {
            val prev = ordered[i - 1]
            val cur = ordered[i]
            if (prev.charging || cur.charging) continue

            val gap = cur.timestamp - prev.timestamp
            if (gap <= 0 || gap > maxGapMillis) continue

            val drop = prev.level - cur.level
            if (drop < 0) continue

            droppedPercent += drop
            hours += gap / 3_600_000.0
            intervals++
        }

        val rate = if (hours > 0) droppedPercent / hours else null
        return DrainStats(percentPerHour = rate, intervals = intervals)
    }
}
