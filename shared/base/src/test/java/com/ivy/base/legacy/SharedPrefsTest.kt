package com.ivy.base.legacy

import android.content.Context
import android.content.SharedPreferences
import app.cash.turbine.test
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SharedPrefsTest {
    private val context = mockk<Context>()
    private val preferences = mockk<SharedPreferences>()
    private val listener = slot<SharedPreferences.OnSharedPreferenceChangeListener>()

    private lateinit var sharedPrefs: SharedPrefs
    private var hideBalance = false

    @Before
    fun setUp() {
        every { context.getSharedPreferences(any<String>(), any<Int>()) } returns preferences
        every {
            preferences.getBoolean(SharedPrefs.HIDE_CURRENT_BALANCE, false)
        } answers { hideBalance }
        every {
            preferences.registerOnSharedPreferenceChangeListener(capture(listener))
        } just runs
        every {
            preferences.unregisterOnSharedPreferenceChangeListener(
                any<SharedPreferences.OnSharedPreferenceChangeListener>()
            )
        } just runs

        sharedPrefs = SharedPrefs(context)
    }

    @Test
    fun `observeBoolean emits stored value and subsequent preference changes`() = runTest {
        sharedPrefs.observeBoolean(SharedPrefs.HIDE_CURRENT_BALANCE, false).test {
            awaitItem() shouldBe false

            hideBalance = true
            listener.captured.onSharedPreferenceChanged(
                preferences,
                SharedPrefs.HIDE_CURRENT_BALANCE
            )

            awaitItem() shouldBe true
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observeBoolean unregisters its listener when collection is cancelled`() = runTest {
        val collection = backgroundScope.launch {
            sharedPrefs.observeBoolean(SharedPrefs.HIDE_CURRENT_BALANCE, false).collect { }
        }

        runCurrent()
        collection.cancel()
        collection.join()

        verify(exactly = 1) {
            preferences.unregisterOnSharedPreferenceChangeListener(listener.captured)
        }
    }
}
