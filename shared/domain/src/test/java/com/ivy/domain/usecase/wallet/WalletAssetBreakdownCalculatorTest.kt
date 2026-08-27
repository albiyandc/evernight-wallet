package com.ivy.domain.usecase.wallet

import com.ivy.data.model.primitive.AssetCode
import com.ivy.data.model.primitive.NonZeroDouble
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.Test

class WalletAssetBreakdownCalculatorTest {

    @Test
    fun `returns empty maps for empty account balances`() {
        val result = WalletAssetBreakdownCalculator.calculate(accountBalances = emptyList())

        result.available shouldBe emptyMap()
        result.locked shouldBe emptyMap()
        result.total shouldBe emptyMap()
    }

    @Test
    fun `partitions account balances and calculates total per asset`() {
        val result = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(70.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.USD to amount(30.0)),
                ),
            ),
        )

        result.available shouldBe mapOf(AssetCode.USD to amount(70.0))
        result.locked shouldBe mapOf(AssetCode.USD to amount(30.0))
        result.total shouldBe mapOf(AssetCode.USD to amount(100.0))
    }

    @Test
    fun `puts all included accounts in available`() {
        val result = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(30.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(20.0)),
                ),
            ),
        )

        result.available shouldBe mapOf(AssetCode.USD to amount(50.0))
        result.locked shouldBe emptyMap()
        result.total shouldBe mapOf(AssetCode.USD to amount(50.0))
    }

    @Test
    fun `puts all excluded accounts in locked`() {
        val result = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.USD to amount(30.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.USD to amount(20.0)),
                ),
            ),
        )

        result.available shouldBe emptyMap()
        result.locked shouldBe mapOf(AssetCode.USD to amount(50.0))
        result.total shouldBe mapOf(AssetCode.USD to amount(50.0))
    }

    @Test
    fun `preserves negative balances`() {
        val result = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(-25.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.USD to amount(-10.0)),
                ),
            ),
        )

        result.available shouldBe mapOf(AssetCode.USD to amount(-25.0))
        result.locked shouldBe mapOf(AssetCode.USD to amount(-10.0))
        result.total shouldBe mapOf(AssetCode.USD to amount(-35.0))
    }

    @Test
    fun `fails explicitly when a bucket sum overflows`() {
        shouldThrow<IllegalArgumentException> {
            WalletAssetBreakdownCalculator.calculate(
                accountBalances = listOf(
                    AccountBalanceSnapshot(
                        includeInBalance = true,
                        balances = mapOf(AssetCode.USD to amount(Double.MAX_VALUE)),
                    ),
                    AccountBalanceSnapshot(
                        includeInBalance = true,
                        balances = mapOf(AssetCode.USD to amount(Double.MAX_VALUE)),
                    ),
                ),
            )
        }
    }

    @Test
    fun `keeps currencies separate without exchange`() {
        val result = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(
                        AssetCode.USD to amount(70.0),
                        AssetCode.EUR to amount(40.0),
                    ),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(
                        AssetCode.USD to amount(30.0),
                        AssetCode.EUR to amount(10.0),
                    ),
                ),
            ),
        )

        result.available shouldBe mapOf(
            AssetCode.USD to amount(70.0),
            AssetCode.EUR to amount(40.0),
        )
        result.locked shouldBe mapOf(
            AssetCode.USD to amount(30.0),
            AssetCode.EUR to amount(10.0),
        )
        result.total shouldBe mapOf(
            AssetCode.USD to amount(100.0),
            AssetCode.EUR to amount(50.0),
        )
    }

    @Test
    fun `removes currencies whose sums cancel to zero`() {
        val result = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(70.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(-70.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.EUR to amount(30.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.EUR to amount(-30.0)),
                ),
            ),
        )

        result.available shouldBe emptyMap()
        result.locked shouldBe emptyMap()
        result.total shouldBe emptyMap()
    }

    @Test
    fun `preserves total when an account is rebucketed`() {
        val before = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(100.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.USD to amount(40.0)),
                ),
            ),
        )
        val after = WalletAssetBreakdownCalculator.calculate(
            accountBalances = listOf(
                AccountBalanceSnapshot(
                    includeInBalance = true,
                    balances = mapOf(AssetCode.USD to amount(75.0)),
                ),
                AccountBalanceSnapshot(
                    includeInBalance = false,
                    balances = mapOf(AssetCode.USD to amount(65.0)),
                ),
            ),
        )

        before.available shouldBe mapOf(AssetCode.USD to amount(100.0))
        before.locked shouldBe mapOf(AssetCode.USD to amount(40.0))
        before.total shouldBe mapOf(AssetCode.USD to amount(140.0))
        after.available shouldBe mapOf(AssetCode.USD to amount(75.0))
        after.locked shouldBe mapOf(AssetCode.USD to amount(65.0))
        after.total shouldBe before.total
    }

    private fun amount(value: Double): NonZeroDouble = NonZeroDouble.unsafe(value)
}
