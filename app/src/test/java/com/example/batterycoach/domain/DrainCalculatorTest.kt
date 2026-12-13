package com.example.batterycoach.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DrainCalculatorTest {

    private val hour = 3_600_000L

    private fun s(t: Long, level: Int, charging: Boolean = false) =
        BatterySample(timestamp = t, level = level, charging = charging, tempTenthsC = 300)

    @Test
    fun steadyDrainOverTwoHours() {
        val samples = listOf(s(0, 80), s(hour, 74), s(2 * hour, 68))
        val stats = DrainCalculator.compute(samples)
        assertEquals(6.0, stats.percentPerHour!!, 0.0001)
        assertEquals(2, stats.intervals)
    }

    @Test
    fun chargingIntervalsAreIgnored() {
        val samples = listOf(
            s(0, 50),
            s(hour, 60, charging = true),   // charging: skipped
            s(2 * hour, 58),                // unplugged interval starts at a charging sample: skipped
            s(3 * hour, 52),                // counted: 6 % in 1 h
        )
        val stats = DrainCalculator.compute(samples)
        assertEquals(6.0, stats.percentPerHour!!, 0.0001)
        assertEquals(1, stats.intervals)
    }

    @Test
    fun gapLongerThanMaxIsIgnored() {
        val samples = listOf(s(0, 90), s(5 * hour, 40), s(5 * hour + hour, 34))
        val stats = DrainCalculator.compute(samples)
        // Only the 1-hour pair counts: 6 % over 1 h.
        assertEquals(6.0, stats.percentPerHour!!, 0.0001)
        assertEquals(1, stats.intervals)
    }

    @Test
    fun levelRiseIsIgnored() {
        val samples = listOf(s(0, 20), s(hour, 35))
        assertNull(DrainCalculator.compute(samples).percentPerHour)
    }

    @Test
    fun notEnoughDataReturnsNull() {
        assertNull(DrainCalculator.compute(emptyList()).percentPerHour)
        assertNull(DrainCalculator.compute(listOf(s(0, 80))).percentPerHour)
    }

    @Test
    fun unsortedInputIsSorted() {
        val samples = listOf(s(2 * hour, 68), s(0, 80), s(hour, 74))
        assertEquals(6.0, DrainCalculator.compute(samples).percentPerHour!!, 0.0001)
    }
}
