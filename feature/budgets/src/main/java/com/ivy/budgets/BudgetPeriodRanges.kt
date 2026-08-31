package com.ivy.budgets

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

private const val DaysInIsoWeek = 7

data class BudgetPeriodRange(
    val fromInclusive: Instant,
    val toExclusive: Instant,
) {
    init {
        require(fromInclusive < toExclusive) {
            "Budget period must have a positive duration"
        }
    }
}

fun BudgetPeriodRange.contains(time: Instant): Boolean =
    !time.isBefore(fromInclusive) && time.isBefore(toExclusive)

fun BudgetPeriodRange.intersect(other: BudgetPeriodRange): BudgetPeriodRange? {
    val from = maxOf(fromInclusive, other.fromInclusive)
    val to = minOf(toExclusive, other.toExclusive)
    return if (from < to) BudgetPeriodRange(from, to) else null
}

object BudgetPeriodRanges {
    fun currentLocalIsoWeek(now: Instant, zoneId: ZoneId): BudgetPeriodRange {
        val localDate = now.atZone(zoneId).toLocalDate()
        val monday = localDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return BudgetPeriodRange(
            fromInclusive = monday.atStartOfDay(zoneId).toInstant(),
            toExclusive = monday.plusDays(DaysInIsoWeek.toLong()).atStartOfDay(zoneId).toInstant(),
        )
    }

    fun currentLocalIsoWeekWithin(
        now: Instant,
        zoneId: ZoneId,
        monthlyRange: BudgetPeriodRange,
    ): BudgetPeriodRange? = currentLocalIsoWeek(now, zoneId).intersect(monthlyRange)
}

fun LocalDate.atStartOfDayInstant(zoneId: ZoneId): Instant = atStartOfDay(zoneId).toInstant()
