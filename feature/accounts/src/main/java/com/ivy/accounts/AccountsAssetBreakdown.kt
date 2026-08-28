package com.ivy.accounts

import androidx.compose.runtime.Immutable
import com.ivy.data.model.primitive.AssetCode
import com.ivy.data.model.primitive.NonZeroDouble
import com.ivy.domain.usecase.wallet.WalletAssetBreakdown
import com.ivy.legacy.utils.format
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import java.util.Locale

/** A native-currency amount ready for display in the Accounts summary. */
@Immutable
data class AccountsAssetAmount(
    val currency: String,
    val amount: Double,
)

internal fun AccountsAssetAmount.toDisplayText(hideBalance: Boolean): String =
    if (hideBalance) {
        "**** $currency"
    } else {
        "${amount.format(currency)} $currency"
    }

/** Immutable presentation data for the three wallet asset meanings. */
@Immutable
data class AccountsAssetBreakdown(
    val available: ImmutableList<AccountsAssetAmount>,
    val locked: ImmutableList<AccountsAssetAmount>,
    val total: ImmutableList<AccountsAssetAmount>,
) {
    companion object {
        val Empty = AccountsAssetBreakdown(
            available = persistentListOf(),
            locked = persistentListOf(),
            total = persistentListOf(),
        )
    }
}

/**
 * Converts native balances to a stable presentation order. The preferred
 * currency is first when present; all other currencies remain separate and
 * sorted by their asset code.
 */
internal fun Map<AssetCode, NonZeroDouble>.toAccountsAssetAmounts(
    preferredCurrency: String,
): ImmutableList<AccountsAssetAmount> {
    val normalizedPreferredCurrency = preferredCurrency.trim().uppercase(Locale.ROOT)
    val orderedEntries = entries.sortedBy { it.key.code }.toMutableList()
    val preferredIndex = orderedEntries.indexOfFirst {
        it.key.code == normalizedPreferredCurrency
    }
    if (preferredIndex >= 0) {
        orderedEntries.add(0, orderedEntries.removeAt(preferredIndex))
    }

    if (orderedEntries.isEmpty()) {
        return persistentListOf(
            AccountsAssetAmount(currency = normalizedPreferredCurrency, amount = 0.0)
        )
    }

    return orderedEntries.map { (asset, amount) ->
        AccountsAssetAmount(currency = asset.code, amount = amount.value)
    }.toImmutableList()
}

internal fun WalletAssetBreakdown.toAccountsAssetBreakdown(
    preferredCurrency: String,
): AccountsAssetBreakdown = AccountsAssetBreakdown(
    available = available.toAccountsAssetAmounts(preferredCurrency),
    locked = locked.toAccountsAssetAmounts(preferredCurrency),
    total = total.toAccountsAssetAmounts(preferredCurrency),
)
