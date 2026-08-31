package com.ivy.wallet.domain.deprecated.logic.model

data class CreateBudgetData(
    val name: String,
    val amount: Double,
    // Null keeps the DTO compatible with callers and old backup data without a target.
    @Suppress("DataClassDefaultValues")
    val weeklyAmount: Double? = null,
    val categoryIdsSerialized: String,
    val accountIdsSerialized: String
)
