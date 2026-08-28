package com.ivy.budgets

import com.ivy.legacy.datamodel.Budget
import io.kotest.matchers.doubles.shouldBeExactly
import io.kotest.matchers.shouldBe
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID

class BudgetProgressCalculatorTest {

    private val zone = ZoneId.of("Asia/Jakarta")

    @Test
    fun `current week starts Monday and excludes next Monday`() {
        val monday = LocalDateTime.of(2026, 8, 24, 0, 0).atZone(zone).toInstant()
        val sundayNight = LocalDate.of(2026, 8, 30).atTime(LocalTime.MAX).atZone(zone).toInstant()
        val nextMonday = LocalDateTime.of(2026, 8, 31, 0, 0).atZone(zone).toInstant()

        val range = BudgetPeriodRanges.currentLocalIsoWeek(monday, zone)

        range.fromInclusive shouldBe monday
        range.contains(sundayNight) shouldBe true
        range.contains(nextMonday) shouldBe false
    }

    @Test
    fun `weekly range is intersected with active monthly range`() {
        val now = LocalDateTime.of(2026, 8, 27, 12, 0).atZone(zone).toInstant()
        val monthly = BudgetPeriodRange(
            fromInclusive = localInstant(LocalDate.of(2026, 8, 26)),
            toExclusive = localInstant(LocalDate.of(2026, 9, 1))
        )

        val range = BudgetPeriodRanges.currentLocalIsoWeekWithin(now, zone, monthly)

        range?.fromInclusive shouldBe localInstant(LocalDate.of(2026, 8, 26))
        range?.toExclusive shouldBe localInstant(LocalDate.of(2026, 8, 31))
    }

    @Test
    fun `local week remains correct across a timezone and year boundary`() {
        val zone = ZoneId.of("America/Los_Angeles")
        val localNewYear = LocalDateTime.of(2027, 1, 1, 10, 0).atZone(zone).toInstant()

        val range = BudgetPeriodRanges.currentLocalIsoWeek(localNewYear, zone)

        range.fromInclusive shouldBe LocalDateTime.of(2026, 12, 28, 0, 0).atZone(zone).toInstant()
        range.toExclusive shouldBe LocalDateTime.of(2027, 1, 4, 0, 0).atZone(zone).toInstant()
    }

    @Test
    fun `monthly and weekly progress apply filters and exclude future expenses`() {
        val account = UUID.randomUUID()
        val category = UUID.randomUUID()
        val now = LocalDateTime.of(2026, 8, 27, 12, 0).atZone(zone).toInstant()
        val monthly = BudgetPeriodRange(
            fromInclusive = localInstant(LocalDate.of(2026, 8, 1)),
            toExclusive = localInstant(LocalDate.of(2026, 9, 1))
        )
        val weekly = BudgetPeriodRange(
            fromInclusive = localInstant(LocalDate.of(2026, 8, 24)),
            toExclusive = localInstant(LocalDate.of(2026, 8, 31))
        )
        val budget = budget(
            amount = 1_000.0,
            weeklyAmount = 250.0,
            accountId = account,
            categoryId = category
        )
        val expenses = listOf(
            BudgetExpense(localInstant(LocalDate.of(2026, 8, 25)), account, category, 50.0),
            BudgetExpense(localInstant(LocalDate.of(2026, 8, 10)), account, category, 30.0),
            BudgetExpense(localInstant(LocalDate.of(2026, 8, 25)), UUID.randomUUID(), category, 90.0),
            BudgetExpense(localInstant(LocalDate.of(2026, 8, 25)), account, UUID.randomUUID(), 80.0),
            BudgetExpense(localInstant(LocalDate.of(2026, 8, 28)), account, category, 100.0)
        )

        val progress = BudgetProgressCalculator.calculate(
            budget = budget,
            expenses = expenses,
            now = now,
            monthlyRange = monthly,
            weeklyRange = weekly
        )

        progress.monthlySpent shouldBeExactly 80.0
        val weeklySpent = progress.weeklySpent ?: error("weekly progress is required")
        weeklySpent shouldBeExactly 50.0
    }

    @Test
    fun `monthly-only budget has no weekly progress`() {
        val now = Instant.parse("2026-08-27T12:00:00Z")
        val range = BudgetPeriodRange(Instant.parse("2026-08-01T00:00:00Z"), Instant.parse("2026-09-01T00:00:00Z"))
        val progress = BudgetProgressCalculator.calculate(
            budget = budget(amount = 1_000.0),
            expenses = listOf(BudgetExpense(now, UUID.randomUUID(), null, 100.0)),
            now = now,
            monthlyRange = range,
            weeklyRange = range
        )

        progress.monthlySpent shouldBeExactly 100.0
        progress.weeklySpent shouldBe null
    }

    private fun budget(
        amount: Double,
        weeklyAmount: Double? = null,
        accountId: UUID? = null,
        categoryId: UUID? = null
    ) = Budget(
        name = "Food",
        amount = amount,
        weeklyAmount = weeklyAmount,
        categoryIdsSerialized = categoryId?.let { Budget.serialize(listOf(it)) },
        accountIdsSerialized = accountId?.let { Budget.serialize(listOf(it)) },
        orderId = 0.0
    )

    private fun localInstant(date: LocalDate): Instant = date.atStartOfDay(zone).toInstant()
}
