package com.ivy.budgets

import com.ivy.legacy.datamodel.Budget
import java.time.Instant
import java.util.UUID

// Legacy budget filters are serialized as UUIDs; this DTO bridges them into calculation safely.
@Suppress("DataClassTypedIDs")
data class BudgetExpense(
    val time: Instant,
    val accountId: UUID,
    val categoryId: UUID?,
    val amount: Double,
)

data class BudgetProgress(
    val monthlySpent: Double,
    val weeklySpent: Double?,
)

object BudgetProgressCalculator {
    fun calculate(
        budget: Budget,
        expenses: List<BudgetExpense>,
        now: Instant,
        monthlyRange: BudgetPeriodRange,
        weeklyRange: BudgetPeriodRange?,
    ): BudgetProgress {
        val accountFilter = budget.parseAccountIds()
        val categoryFilter = budget.parseCategoryIds()
        val matchingExpenses = expenses.asSequence()
            .filter { !it.time.isAfter(now) }
            .filter { monthlyRange.contains(it.time) }
            .filter { accountFilter.isEmpty() || it.accountId in accountFilter }
            .filter { categoryFilter.isEmpty() || it.categoryId in categoryFilter }
            .toList()

        return BudgetProgress(
            monthlySpent = matchingExpenses.sumOf { it.amount },
            weeklySpent = budget.weeklyAmount?.let {
                val range = weeklyRange ?: return@let 0.0
                matchingExpenses
                    .asSequence()
                    .filter { range.contains(it.time) }
                    .sumOf { it.amount }
            }
        )
    }
}
