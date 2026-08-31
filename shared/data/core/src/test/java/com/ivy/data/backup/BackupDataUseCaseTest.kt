package com.ivy.data.backup

import com.ivy.base.TestDispatchersProvider
import com.ivy.base.di.KotlinxSerializationModule
import com.ivy.data.DataObserver
import com.ivy.data.db.dao.fake.FakeAccountDao
import com.ivy.data.db.dao.fake.FakeBudgetDao
import com.ivy.data.db.dao.fake.FakeCategoryDao
import com.ivy.data.db.dao.fake.FakeLoanDao
import com.ivy.data.db.dao.fake.FakeLoanRecordDao
import com.ivy.data.db.dao.fake.FakePlannedPaymentDao
import com.ivy.data.db.dao.fake.FakeSettingsDao
import com.ivy.data.db.dao.fake.FakeTagAssociationDao
import com.ivy.data.db.dao.fake.FakeTagDao
import com.ivy.data.db.dao.fake.FakeTransactionDao
import com.ivy.data.db.entity.BudgetEntity
import com.ivy.data.repository.AccountRepository
import com.ivy.data.repository.CurrencyRepository
import com.ivy.data.repository.fake.fakeRepositoryMemoFactory
import com.ivy.data.repository.mapper.AccountMapper
import com.ivy.data.testResource
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.UUID

class BackupDataUseCaseTest {
    private fun newBackupDataUseCase(
        accountDao: FakeAccountDao = FakeAccountDao(),
        categoryDao: FakeCategoryDao = FakeCategoryDao(),
        transactionDao: FakeTransactionDao = FakeTransactionDao(),
        plannedPaymentDao: FakePlannedPaymentDao = FakePlannedPaymentDao(),
        budgetDao: FakeBudgetDao = FakeBudgetDao(),
        settingsDao: FakeSettingsDao = FakeSettingsDao(),
        loanDao: FakeLoanDao = FakeLoanDao(),
        loanRecordDao: FakeLoanRecordDao = FakeLoanRecordDao(),
        tagDao: FakeTagDao = FakeTagDao(),
        tagAssociationDao: FakeTagAssociationDao = FakeTagAssociationDao(),
        accountRepository: AccountRepository? = null,
    ): BackupDataUseCase {
        val accountMapper = AccountMapper(
            CurrencyRepository(
                settingsDao = settingsDao,
                writeSettingsDao = settingsDao,
                dispatchersProvider = TestDispatchersProvider,
            )
        )
        val repository = accountRepository ?: AccountRepository(
            accountDao = accountDao,
            writeAccountDao = accountDao,
            mapper = accountMapper,
            dispatchersProvider = TestDispatchersProvider,
            memoFactory = fakeRepositoryMemoFactory(),
        )
        return BackupDataUseCase(
            accountDao = accountDao,
            accountRepository = repository,
            accountMapper = accountMapper,
            categoryRepository = mockk(relaxed = true),
            tagRepository = mockk(relaxed = true),
            budgetDao = budgetDao,
            categoryDao = categoryDao,
            loanRecordDao = loanRecordDao,
            loanDao = loanDao,
            plannedPaymentRuleDao = plannedPaymentDao,
            transactionDao = transactionDao,
            accountWriter = accountDao,
            transactionWriter = transactionDao,
            settingsDao = settingsDao,
            categoryWriter = categoryDao,
            settingsWriter = settingsDao,
            budgetWriter = budgetDao,
            loanWriter = loanDao,
            loanRecordWriter = loanRecordDao,
            plannedPaymentRuleWriter = plannedPaymentDao,

            context = mockk(relaxed = true),
            sharedPrefs = mockk(relaxed = true),
            json = KotlinxSerializationModule.provideJson(),
            dispatchersProvider = TestDispatchersProvider,
            fileSystem = mockk(relaxed = true),
            dataObserver = DataObserver(),
            tagsReader = tagDao,
            tagsWriter = tagDao,
            tagAssociationReader = tagAssociationDao,
            tagAssociationWriter = tagAssociationDao,
            backupTransactionRunner = BackupTransactionRunner { block -> block() },
        )
    }

    private suspend fun backupTestCase(backupVersion: String) {
        // given
        val originalBackupUseCase = newBackupDataUseCase()
        val backupJsonData = testResource("backups/$backupVersion.json")
            .readText(Charsets.UTF_16)

        // when
        val importedDataRes = originalBackupUseCase.importJson(backupJsonData, onProgress = {})

        // then
        importedDataRes.accountsImported shouldBeGreaterThan 0
        importedDataRes.transactionsImported shouldBeGreaterThan 0
        importedDataRes.categoriesImported shouldBeGreaterThan 0
        importedDataRes.failedRows.size shouldBe 0

        // Also - exporting and re-importing the data should work
        // given
        val exportedJson = originalBackupUseCase.generateJsonBackup()

        // when
        val freshBackupUseCase = newBackupDataUseCase()
        val reImportedDataRes = freshBackupUseCase.importJson(exportedJson, onProgress = {})
        // then
        reImportedDataRes shouldBe importedDataRes

        // Finally, exporting again should yield the same result
        freshBackupUseCase.generateJsonBackup() shouldBe exportedJson
    }

    @Test
    fun `backup compatibility with 450 (150)`() = runTest {
        backupTestCase("450-150")
    }

    @Test
    fun `weekly budget target survives backup round trip`() = runTest {
        val sourceBudgetDao = FakeBudgetDao()
        sourceBudgetDao.save(
            BudgetEntity(
                name = "Synthetic budget",
                amount = 1_000.0,
                weeklyAmount = 250.0,
                categoryIdsSerialized = null,
                accountIdsSerialized = null,
                orderId = 0.0,
                id = UUID.randomUUID(),
            )
        )
        val exported = newBackupDataUseCase(budgetDao = sourceBudgetDao)
            .generateJsonBackup()

        val restoredBudgetDao = FakeBudgetDao()
        newBackupDataUseCase(budgetDao = restoredBudgetDao)
            .importJson(exported, onProgress = {})

        restoredBudgetDao.findAll().single().weeklyAmount shouldBe 250.0
    }

    @Test
    fun `importing an older backup restores the transaction snapshot`() = runTest {
        val transactionDao = FakeTransactionDao()
        val backupUseCase = newBackupDataUseCase(transactionDao = transactionDao)
        val backupJsonData = testResource("backups/450-150.json")
            .readText(Charsets.UTF_16)

        backupUseCase.importJson(backupJsonData, onProgress = {})
        val transactionsAtBackup = transactionDao.findAll()
        val transactionAddedAfterBackup = transactionsAtBackup.first().copy(
            amount = transactionsAtBackup.first().amount + 1.0,
            id = UUID.randomUUID(),
        )
        transactionDao.save(transactionAddedAfterBackup)
        transactionDao.findAll().size shouldBe transactionsAtBackup.size + 1

        backupUseCase.importJson(backupJsonData, onProgress = {})

        transactionDao.findAll().size shouldBe transactionsAtBackup.size
    }

    @Test
    fun `restore invalidates a preloaded account cache`() = runTest {
        val accountDao = FakeAccountDao()
        val settingsDao = FakeSettingsDao()
        val accountMapper = AccountMapper(
            CurrencyRepository(
                settingsDao = settingsDao,
                writeSettingsDao = settingsDao,
                dispatchersProvider = TestDispatchersProvider,
            )
        )
        val accountRepository = AccountRepository(
            accountDao = accountDao,
            writeAccountDao = accountDao,
            mapper = accountMapper,
            dispatchersProvider = TestDispatchersProvider,
            memoFactory = fakeRepositoryMemoFactory(),
        )
        val backupUseCase = newBackupDataUseCase(
            accountDao = accountDao,
            accountRepository = accountRepository,
        )
        val backupJsonData = testResource("backups/450-150.json")
            .readText(Charsets.UTF_16)

        backupUseCase.importJson(backupJsonData, onProgress = {})
        val accountsAtBackup = accountDao.findAll()
        accountRepository.findAll()
        val staleAccount = accountsAtBackup.first().copy(
            name = "Stale account",
            id = UUID.randomUUID(),
        )
        accountDao.save(staleAccount)

        backupUseCase.importJson(backupJsonData, onProgress = {})

        accountRepository.findAll().map { it.id.value } shouldBe
            accountsAtBackup.map { it.id }
    }

}
