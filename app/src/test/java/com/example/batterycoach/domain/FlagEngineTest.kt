package com.example.batterycoach.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlagEngineTest {

    private val hour = 3_600_000L

    private fun app(
        fg: Long,
        opens: Int,
        bucket: StandbyBucket? = StandbyBucket.ACTIVE,
    ) = AppUsage("pkg.test", "Test", fg, opens, bucket)

    @Test
    fun heavyButFewOpensIsFlagged() {
        val flags = FlagEngine.flagsFor(app(fg = 3 * hour, opens = 1))
        assertTrue(flags.any { it is Flag.HeavyButRarelyOpened })
        val reason = FlagEngine.reason(flags.first { it is Flag.HeavyButRarelyOpened })
        assertEquals("Used 3h 00m · opened 1×", reason)
    }

    @Test
    fun heavyAndOftenOpenedIsNotFlaggedAsRare() {
        val flags = FlagEngine.flagsFor(app(fg = 3 * hour, opens = 40))
        assertTrue(flags.none { it is Flag.HeavyButRarelyOpened })
    }

    @Test
    fun restrictedBucketWithUseIsFlagged() {
        val flags = FlagEngine.flagsFor(app(fg = 600_000, opens = 5, bucket = StandbyBucket.RESTRICTED))
        assertTrue(flags.any { it is Flag.RestrictedBucket })
    }

    @Test
    fun restrictedBucketWithNoUseIsNotFlagged() {
        val flags = FlagEngine.flagsFor(app(fg = 0, opens = 0, bucket = StandbyBucket.RESTRICTED))
        assertTrue(flags.isEmpty())
    }

    @Test
    fun veryHeavyUsageIsHighSeverityAndSortedFirst() {
        val flags = FlagEngine.flagsFor(app(fg = 3 * hour, opens = 1, bucket = StandbyBucket.RARE))
        assertEquals(Severity.HIGH, flags.first().severity)
        assertTrue(flags.first() is Flag.HighUsage)
    }

    @Test
    fun lightAppHasNoFlags() {
        assertTrue(FlagEngine.flagsFor(app(fg = 10 * 60_000, opens = 3)).isEmpty())
    }

    @Test
    fun durationFormatting() {
        assertEquals("45m", FlagEngine.formatDuration(45 * 60_000))
        assertEquals("2h 05m", FlagEngine.formatDuration(2 * hour + 5 * 60_000))
    }
}
