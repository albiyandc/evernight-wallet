package com.ivy.domain.usecase.wallet

import com.ivy.base.time.TimeProvider
import com.ivy.data.repository.AccountRepository
import com.ivy.data.repository.TransactionRepository
import com.ivy.domain.usecase.account.AccountBalanceUseCase
import javax.inject.Inject

/**
 * Calculates the wallet asset breakdown from all active accounts.
 *
 * Account balances are intentionally requested in their native assets. The
 * caller can therefore render available, locked, and total balances without
 * adding currencies together or losing an exchange failure as zero.
 */
class WalletAssetBreakdownUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
    private val accountBalanceUseCase: AccountBalanceUseCase,
    private val transactionRepository: TransactionRepository,
    private val timeProvider: TimeProvider,
) {

    suspend fun calculate(): WalletAssetBreakdown {
        val now = timeProvider.utcNow()
        val transactions = transactionRepository.findAll()
            .filter { transaction -> !transaction.time.isAfter(now) }
        val accountSnapshots = accountRepository.findAll().map { account ->
            AccountBalanceSnapshot(
                includeInBalance = account.includeInBalance,
                balances = accountBalanceUseCase.calculate(account.id, transactions),
            )
        }

        return WalletAssetBreakdownCalculator.calculate(accountSnapshots)
    }
}
