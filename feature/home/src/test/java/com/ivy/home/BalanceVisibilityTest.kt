package com.ivy.home

import io.kotest.matchers.shouldBe
import org.junit.Test

class BalanceVisibilityTest {
    @Test
    fun `persisted hidden preference is applied before the first frame`() {
        BalanceVisibilityState(
            persistedHidden = true,
            temporarilyRevealed = false,
        ).isHidden shouldBe true
    }

    @Test
    fun `settings changes update the living dashboard state`() {
        val state = BalanceVisibilityState(
            persistedHidden = true,
            temporarilyRevealed = false,
        )

        state.onPreferenceChanged(false).isHidden shouldBe false
        state.onPreferenceChanged(true).isHidden shouldBe true
    }

    @Test
    fun `temporary reveal does not change the persisted preference`() {
        val state = BalanceVisibilityState(
            persistedHidden = true,
            temporarilyRevealed = false,
        )

        val revealed = state.revealTemporarily()
        revealed.isHidden shouldBe false
        revealed.onRevealExpired().isHidden shouldBe true
    }

    @Test
    fun `new hidden preference wins over an active temporary reveal`() {
        val state = BalanceVisibilityState(
            persistedHidden = true,
            temporarilyRevealed = false,
        )
            .revealTemporarily()

        state.onPreferenceChanged(true).isHidden shouldBe true
    }

    @Test
    fun `new visible preference stays visible after an active temporary reveal`() {
        val state = BalanceVisibilityState(
            persistedHidden = true,
            temporarilyRevealed = false,
        )
            .revealTemporarily()

        state.onPreferenceChanged(false).isHidden shouldBe false
        state.onPreferenceChanged(false).onRevealExpired().isHidden shouldBe false
    }
}
