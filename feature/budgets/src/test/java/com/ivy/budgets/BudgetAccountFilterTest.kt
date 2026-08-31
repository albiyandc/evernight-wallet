package com.ivy.budgets

import com.ivy.legacy.datamodel.Budget
import io.kotest.matchers.doubles.shouldBeExactly
import io.kotest.matchers.shouldBe
import org.junit.Test
import java.time.Instant
import java.util.UUID

class BudgetAccountFilterTest {

    @Test
    fun `selected daily wallet excludes emergency fund expense with same category`() {
        val dailyWalletId = UUID.randomUUID()
        val emergencyFundId = UUID.randomUUID()
        val mealCategoryId = UUID.randomUUID()
        val now = Instant.parse("2026-08-29T10:00:00Z")
        val month = BudgetPeriodRange(
            fromInclusive = Instant.parse("2026-08-01T00:00:00Z"),
            toExclusive = Instant.parse("2026-09-01T00:00:00Z")
        )
        val budget = Budget(
            name = "Meals from daily wallet",
            amount = 1_000.0,
            categoryIdsSerialized = null,
            accountIdsSerialized = null,
            orderId = 0.0
        )

        val selectedAccountIds = toggleBudgetFilterId(emptyList(), dailyWalletId)
        val savedBudgetData = BudgetModalFormData(
            name = budget.name,
            amount = budget.amount,
            weeklyAmount = null,
            categoryIds = listOf(mealCategoryId),
            accountIds = selectedAccountIds,
        ).toCreateBudgetData()

        val savedBudget = budget.copy(
            categoryIdsSerialized = savedBudgetData.categoryIdsSerialized,
            accountIdsSerialized = savedBudgetData.accountIdsSerialized,
        )
        savedBudgetData.accountIdsSerialized shouldBe dailyWalletId.toString()
        val parsedAccountIds = savedBudget.parseAccountIds()
        parsedAccountIds shouldBe listOf(dailyWalletId)

        val progress = BudgetProgressCalculator.calculate(
            budget = savedBudget,
            expenses = listOf(
                BudgetExpense(now, dailyWalletId, mealCategoryId, 120.0),
                BudgetExpense(now, emergencyFundId, mealCategoryId, 300.0)
            ),
            now = now,
            monthlyRange = month,
            weeklyRange = null
        )

        progress.monthlySpent shouldBeExactly 120.0
    }
}
