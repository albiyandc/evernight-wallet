package com.ivy.wallet.domain.deprecated.logic.model

data class CreateBudgetData(
    val name: String,
    val amount: Double,
    val weeklyAmount: Double? = null,
    val categoryIdsSerialized: String,
    val accountIdsSerialized: String
)
