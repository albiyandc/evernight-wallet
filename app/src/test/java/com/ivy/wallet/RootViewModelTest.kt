package com.ivy.wallet

import android.content.Context
import android.content.Intent
import androidx.lifecycle.viewModelScope
import com.ivy.base.legacy.SharedPrefs
import com.ivy.base.legacy.Theme
import com.ivy.base.legacy.appContext
import com.ivy.data.db.dao.read.SettingsDao
import com.ivy.data.db.entity.SettingsEntity
import com.ivy.data.repository.LegalRepository
import com.ivy.legacy.IvyWalletCtx
import com.ivy.navigation.Navigation
import com.ivy.wallet.domain.deprecated.logic.notification.TransactionReminderLogic
import com.ivy.wallet.migrations.MigrationsManager
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
class RootViewModelTest {
    private lateinit var ivyContext: IvyWalletCtx
    private val navigation = mockk<Navigation>(relaxed = true)
    private val settingsDao = mockk<SettingsDao>()
    private val sharedPrefs = mockk<SharedPrefs>()
    private val transactionReminderLogic = mockk<TransactionReminderLogic>(relaxed = true)
    private val migrationsManager = mockk<MigrationsManager>()
    private val legalRepository = mockk<LegalRepository>()

    private lateinit var viewModel: RootViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        appContext = mockk<Context>(relaxed = true)
        ivyContext = IvyWalletCtx()
        viewModel = RootViewModel(
            ivyContext = ivyContext,
            nav = navigation,
            settingsDao = settingsDao,
            sharedPrefs = sharedPrefs,
            transactionReminderLogic = transactionReminderLogic,
            migrationsManager = migrationsManager,
            legalRepo = legalRepository,
        )

        every { sharedPrefs.getInt(SharedPrefs.START_DATE_OF_MONTH, 1) } returns 1
        every { sharedPrefs.getBoolean(SharedPrefs.APP_LOCK_ENABLED, false) } returns false
        every { sharedPrefs.getBoolean(SharedPrefs.ONBOARDING_COMPLETED, false) } returns true
        coEvery { legalRepository.isDisclaimerAccepted() } returns true
        coEvery { migrationsManager.executeMigrations() } just runs
    }

    @After
    fun tearDown() {
        runBlocking {
            viewModel.viewModelScope.coroutineContext[Job]?.cancelAndJoin()
        }
        Dispatchers.resetMain()
    }

    @Test
    fun `root remains unready until persisted theme has been applied`() = runTest {
        val settingsReadStarted = CountDownLatch(1)
        val releaseSettingsRead = CountDownLatch(1)
        val appLockReadStarted = CompletableDeferred<Unit>()
        every {
            sharedPrefs.getBoolean(SharedPrefs.APP_LOCK_ENABLED, false)
        } answers {
            appLockReadStarted.complete(Unit)
            false
        }
        coEvery { settingsDao.findAll() } answers {
            settingsReadStarted.countDown()
            releaseSettingsRead.await()
            listOf(SettingsEntity(theme = Theme.AMOLED_DARK, currency = "IDR", bufferAmount = 0.0, name = "Test"))
        }

        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))

        viewModel.start(systemDarkMode = false, intent = mockk<Intent>(relaxed = true))
        settingsReadStarted.await(1, TimeUnit.SECONDS) shouldBe true

        // The default IvyContext theme is LIGHT. Content must stay hidden while
        // the persisted AMOLED theme is still being loaded.
        val stateBeforeTheme = withTimeoutOrNull(100L) {
            appLockReadStarted.await()
            viewModel.appLocked.filterNotNull().first()
        }
        stateBeforeTheme shouldBe null
        appLockReadStarted.isCompleted shouldBe false
        viewModel.appLocked.value shouldBe null
        ivyContext.theme shouldBe Theme.LIGHT

        releaseSettingsRead.countDown()
        withTimeout(1_000L) {
            viewModel.appLocked.filterNotNull().first()
        }

        appLockReadStarted.isCompleted shouldBe true
        ivyContext.theme shouldBe Theme.AMOLED_DARK
        viewModel.appLocked.value shouldBe false
    }
}
