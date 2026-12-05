package com.masum.cipher.core.domain.model

import com.masum.cipher.core.util.DateTimeUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TimeRangeCycleTest {
    private val zoneId = ZoneId.of("UTC")

    @Test
    fun cycleStartDateBeforePaydayUsesPreviousMonth() {
        val today = LocalDate.of(2026, 12, 5)
        assertEquals(LocalDate.of(2026, 11, 25), TimeRange.cycleStartDate(today, 25))
    }

    @Test
    fun cycleStartDateOnOrAfterPaydayUsesCurrentMonth() {
        val onPayday = LocalDate.of(2026, 12, 25)
        val afterPayday = LocalDate.of(2026, 12, 28)
        assertEquals(LocalDate.of(2026, 12, 25), TimeRange.cycleStartDate(onPayday, 25))
        assertEquals(LocalDate.of(2026, 12, 25), TimeRange.cycleStartDate(afterPayday, 25))
    }

    @Test
    fun thisAndLastMonthRangesRespectCustomStartDay() {
        val today = LocalDate.of(2026, 12, 5)
        val thisMonth = TimeRange.from(TimePeriod.THIS_MONTH, zoneId = zoneId, budgetStartDay = 25, today = today)
        val lastMonth = TimeRange.from(TimePeriod.LAST_MONTH, zoneId = zoneId, budgetStartDay = 25, today = today)

        val expectedThisStart = LocalDate.of(2026, 11, 25).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val expectedThisEnd = LocalDate.of(2026, 12, 25).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        assertEquals(expectedThisStart, thisMonth.startTime)
        assertEquals(expectedThisEnd, thisMonth.endTime)

        val expectedLastStart = LocalDate.of(2026, 10, 25).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val expectedLastEnd = expectedThisStart - 1
        assertEquals(expectedLastStart, lastMonth.startTime)
        assertEquals(expectedLastEnd, lastMonth.endTime)
    }

    @Test
    fun elapsedAndRemainingDaysWorkAcrossMonthBoundary() {
        val today = LocalDate.of(2026, 3, 2)
        assertEquals(6, DateTimeUtils.elapsedDaysInMonth(zoneId = zoneId, budgetStartDay = 25, today = today))
        assertEquals(23, DateTimeUtils.remainingDaysInMonth(zoneId = zoneId, budgetStartDay = 25, today = today))
    }

    @Test
    fun previousEquivalentRangeMatchesElapsedDaysInCycle() {
        val now = LocalDate.of(2026, 12, 5).atTime(12, 0).atZone(zoneId).toInstant()
        val prev = TimeRange.previousEquivalentRange(TimePeriod.THIS_MONTH, zoneId = zoneId, budgetStartDay = 25, nowInstant = now)!!
        val expectedStart = LocalDate.of(2026, 10, 25).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val expectedEnd = LocalDate.of(2026, 11, 4).atTime(23, 59, 59, 999_000_000).atZone(zoneId).toInstant().toEpochMilli()
        assertEquals(expectedStart, prev.startTime)
        assertEquals(expectedEnd, prev.endTime)
    }

    @Test
    fun endOfMonthDay31ClampsCleanlyWithoutDrift() {
        val midMarch = LocalDate.of(2026, 3, 15)
        val thisMonth = TimeRange.from(TimePeriod.THIS_MONTH, zoneId = zoneId, budgetStartDay = 31, today = midMarch)
        val lastMonth = TimeRange.from(TimePeriod.LAST_MONTH, zoneId = zoneId, budgetStartDay = 31, today = midMarch)

        val expectedFeb28 = LocalDate.of(2026, 2, 28).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val expectedMar31End = LocalDate.of(2026, 3, 31).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        assertEquals(expectedFeb28, thisMonth.startTime)
        assertEquals(expectedMar31End, thisMonth.endTime)

        val expectedJan31 = LocalDate.of(2026, 1, 31).atStartOfDay(zoneId).toInstant().toEpochMilli()
        assertEquals(expectedJan31, lastMonth.startTime)
        assertEquals(expectedFeb28 - 1, lastMonth.endTime)
    }
}
