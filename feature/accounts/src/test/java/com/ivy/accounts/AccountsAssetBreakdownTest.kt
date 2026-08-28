package com.ivy.accounts

import com.ivy.data.model.primitive.AssetCode
import com.ivy.data.model.primitive.NonZeroDouble
import io.kotest.matchers.shouldBe
import org.junit.Test

class AccountsAssetBreakdownTest {

    @Test
    fun `prioritizes the configured currency while keeping every amount`() {
        val amounts = mapOf(
            AssetCode.EUR to amount(25.0),
            AssetCode.USD to amount(70.0),
        ).toAccountsAssetAmounts(preferredCurrency = "USD")

        amounts shouldBe listOf(
            AccountsAssetAmount(currency = "USD", amount = 70.0),
            AccountsAssetAmount(currency = "EUR", amount = 25.0),
        )
    }

    @Test
    fun `uses deterministic native order when preferred currency is absent`() {
        val amounts = mapOf(
            AssetCode.USD to amount(70.0),
            AssetCode.EUR to amount(25.0),
        ).toAccountsAssetAmounts(preferredCurrency = "JPY")

        amounts shouldBe listOf(
            AccountsAssetAmount(currency = "EUR", amount = 25.0),
            AccountsAssetAmount(currency = "USD", amount = 70.0),
        )
    }

    @Test
    fun `uses the configured currency as an empty fallback`() {
        val amounts = emptyMap<AssetCode, NonZeroDouble>()
            .toAccountsAssetAmounts(preferredCurrency = "IDR")

        amounts shouldBe listOf(AccountsAssetAmount(currency = "IDR", amount = 0.0))
    }

    private fun amount(value: Double) = NonZeroDouble.unsafe(value)
}
