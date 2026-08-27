package com.ivy.domain.usecase.wallet

import com.ivy.data.model.primitive.AssetCode
import com.ivy.data.model.primitive.NonZeroDouble

/**
 * The current balance snapshot of one account, grouped by asset.
 *
 * This is deliberately independent from persistence and UI models so callers
 * can provide balances calculated by any account-balance source.
 */
data class AccountBalanceSnapshot(
    val includeInBalance: Boolean,
    val balances: Map<AssetCode, NonZeroDouble>,
)

/**
 * Wallet balances split by the account inclusion setting, without currency
 * conversion. Each map contains only non-zero balances.
 */
data class WalletAssetBreakdown(
    val available: Map<AssetCode, NonZeroDouble>,
    val locked: Map<AssetCode, NonZeroDouble>,
    val total: Map<AssetCode, NonZeroDouble>,
)

/**
 * Calculates the available, locked, and total wallet assets per currency.
 */
object WalletAssetBreakdownCalculator {

    fun calculate(accountBalances: Iterable<AccountBalanceSnapshot>): WalletAssetBreakdown {
        val available = mutableMapOf<AssetCode, NonZeroDouble>()
        val locked = mutableMapOf<AssetCode, NonZeroDouble>()

        for (accountBalance in accountBalances) {
            val target = if (accountBalance.includeInBalance) available else locked
            accountBalance.balances.forEach { (asset, amount) ->
                add(target, asset, amount)
            }
        }

        val total = available.toMutableMap()
        locked.forEach { (asset, amount) ->
            add(total, asset, amount)
        }

        return WalletAssetBreakdown(
            available = available.toMap(),
            locked = locked.toMap(),
            total = total.toMap(),
        )
    }

    private fun add(
        balances: MutableMap<AssetCode, NonZeroDouble>,
        asset: AssetCode,
        amount: NonZeroDouble,
    ) {
        val sum = (balances[asset]?.value ?: 0.0) + amount.value
        if (sum == 0.0) {
            balances.remove(asset)
            return
        }

        balances[asset] = NonZeroDouble.from(sum).fold(
            ifLeft = { error ->
                throw IllegalArgumentException(
                    "Cannot calculate a finite balance for ${asset.code}: $error"
                )
            },
            ifRight = { it },
        )
    }
}
