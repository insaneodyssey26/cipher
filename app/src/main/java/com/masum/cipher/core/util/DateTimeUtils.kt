package com.masum.cipher.core.util

import com.masum.cipher.core.domain.model.TimeRange
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object DateTimeUtils {
    fun currentMonthStart(zoneId: ZoneId = ZoneId.systemDefault(), budgetStartDay: Int = 1, today: LocalDate = LocalDate.now(zoneId)): Long {
        return TimeRange.cycleStartDate(today, budgetStartDay)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    fun todayStart(zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return LocalDate.now(zoneId)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    fun remainingDaysInMonth(zoneId: ZoneId = ZoneId.systemDefault(), budgetStartDay: Int = 1, today: LocalDate = LocalDate.now(zoneId)): Int {
        val cycleStart = TimeRange.cycleStartDate(today, budgetStartDay)
        val nextCycleStart = TimeRange.nextCycleStartDate(cycleStart, budgetStartDay)
        return ChronoUnit.DAYS.between(today, nextCycleStart).toInt().coerceAtLeast(1)
    }

    fun elapsedDaysInMonth(zoneId: ZoneId = ZoneId.systemDefault(), budgetStartDay: Int = 1, today: LocalDate = LocalDate.now(zoneId)): Int {
        val cycleStart = TimeRange.cycleStartDate(today, budgetStartDay)
        return (ChronoUnit.DAYS.between(cycleStart, today).toInt() + 1).coerceAtLeast(1)
    }

    fun utcEpochMillisToLocalStartOfDay(utcEpochMillis: Long, localZoneId: ZoneId = ZoneId.systemDefault()): Long {
        val utcDate = java.time.Instant.ofEpochMilli(utcEpochMillis).atZone(ZoneId.of("UTC")).toLocalDate()
        return utcDate.atStartOfDay(localZoneId).toInstant().toEpochMilli()
    }
}
