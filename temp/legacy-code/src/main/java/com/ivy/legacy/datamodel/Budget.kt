package com.ivy.legacy.datamodel

import androidx.compose.runtime.Immutable
import com.ivy.data.db.entity.BudgetEntity
import java.util.UUID

@Deprecated("Legacy data model. Will be deleted")
@Immutable
data class Budget(
    val name: String,
    val amount: Double,
    // Null means no weekly pacing target and is required for old backup JSON.
    @Suppress("DataClassDefaultValues")
    val weeklyAmount: Double? = null,

    val categoryIdsSerialized: String?,
    val accountIdsSerialized: String?,

    val isSynced: Boolean = false,
    val isDeleted: Boolean = false,

    val orderId: Double,
    val id: UUID = UUID.randomUUID()
) {
    fun toEntity(): BudgetEntity = BudgetEntity(
        name = name,
        amount = amount,
        weeklyAmount = weeklyAmount,
        categoryIdsSerialized = categoryIdsSerialized,
        accountIdsSerialized = accountIdsSerialized,
        isSynced = isSynced,
        isDeleted = isDeleted,
        orderId = orderId,
        id = id,
    )

    companion object {
        fun serialize(ids: List<UUID>): String {
            return ids.joinToString(separator = ",")
        }

        fun isValidWeeklyAmount(monthlyAmount: Double, weeklyAmount: Double?): Boolean {
            return weeklyAmount == null || (
                weeklyAmount.isFinite() && weeklyAmount > 0.0 && weeklyAmount <= monthlyAmount
                )
        }
    }

    fun parseCategoryIds(): List<UUID> {
        return parseIdsString(categoryIdsSerialized)
    }

    fun parseAccountIds(): List<UUID> {
        return parseIdsString(accountIdsSerialized)
    }

    private fun parseIdsString(idsString: String?): List<UUID> {
        return try {
            if (idsString == null) return emptyList()

            idsString
                .split(",")
                .map { UUID.fromString(it) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun validate(): Boolean {
        return name.isNotEmpty() && amount.isFinite() && amount > 0.0 &&
            isValidWeeklyAmount(amount, weeklyAmount)
    }
}
