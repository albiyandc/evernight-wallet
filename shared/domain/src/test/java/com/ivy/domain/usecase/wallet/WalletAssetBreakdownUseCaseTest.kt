package com.ivy.domain.usecase.wallet

import com.ivy.data.model.Account
import com.ivy.data.model.AccountId
import com.ivy.data.model.Transaction
import com.ivy.data.model.primitive.AssetCode
import com.ivy.data.repository.AccountRepository
import com.ivy.data.repository.TransactionRepository
import com.ivy.base.time.TimeProvider
import com.ivy.domain.usecase.account.AccountBalanceUseCase
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.Instant
import java.util.UUID

class WalletAssetBreakdownUseCaseTest {

    private val accountRepository = mockk<AccountRepository>()
    private val accountBalanceUseCase = mockk<AccountBalanceUseCase>()
    private val transactionRepository = mockk<TransactionRepository>()
    private val timeProvider = mockk<TimeProvider>()
    private val useCase = WalletAssetBreakdownUseCase(
        accountRepository = accountRepository,
        accountBalanceUseCase = accountBalanceUseCase,
        transactionRepository = transactionRepository,
        timeProvider = timeProvider,
    )

    @Test
    fun `calculates available locked and total balances from every account`() = runTest {
        val availableAccount = account(includeInBalance = true)
        val lockedAccount = account(includeInBalance = false)
        val now = Instant.parse("2026-08-28T00:00:00Z")
        val past = transactionAt(now.minusSeconds(60))
        val atNow = transactionAt(now)
        val future = transactionAt(now.plusSeconds(60))
        val currentTransactions = listOf(past, atNow)
        coEvery { accountRepository.findAll() } returns listOf(availableAccount, lockedAccount)
        coEvery { transactionRepository.findAll() } returns listOf(past, atNow, future)
        every { timeProvider.utcNow() } returns now
        coEvery {
            accountBalanceUseCase.calculate(availableAccount.id, currentTransactions)
        } returns mapOf(
            AssetCode.USD to nonZero(70.0),
        )
        coEvery {
            accountBalanceUseCase.calculate(lockedAccount.id, currentTransactions)
        } returns mapOf(
            AssetCode.USD to nonZero(30.0),
            AssetCode.EUR to nonZero(10.0),
        )

        useCase.calculate() shouldBe WalletAssetBreakdown(
            available = mapOf(AssetCode.USD to nonZero(70.0)),
            locked = mapOf(
                AssetCode.USD to nonZero(30.0),
                AssetCode.EUR to nonZero(10.0),
            ),
            total = mapOf(
                AssetCode.USD to nonZero(100.0),
                AssetCode.EUR to nonZero(10.0),
            ),
        )

        coVerify(exactly = 1) { transactionRepository.findAll() }
        verify(exactly = 1) { timeProvider.utcNow() }
        coVerify(exactly = 1) {
            accountBalanceUseCase.calculate(availableAccount.id, currentTransactions)
        }
        coVerify(exactly = 1) {
            accountBalanceUseCase.calculate(lockedAccount.id, currentTransactions)
        }
    }

    private fun account(includeInBalance: Boolean): Account {
        val account = mockk<Account>()
        every { account.id } returns AccountId(UUID.randomUUID())
        every { account.includeInBalance } returns includeInBalance
        return account
    }

    private fun nonZero(value: Double) =
        com.ivy.data.model.primitive.NonZeroDouble.unsafe(value)

    private fun transactionAt(time: Instant): Transaction {
        val transaction = mockk<Transaction>()
        every { transaction.time } returns time
        return transaction
    }
}
