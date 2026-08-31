package com.ivy.transaction

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AmountModalLaunchPolicyTest {
    @Test
    fun `new transaction waits until editor data is ready before showing amount input`() {
        assertFalse(
            shouldAutoShowAmountModal(
                isNewTransaction = true,
                editorReady = false,
            )
        )
    }

    @Test
    fun `new transaction shows amount input after editor data is ready`() {
        assertTrue(
            shouldAutoShowAmountModal(
                isNewTransaction = true,
                editorReady = true,
            )
        )
    }

    @Test
    fun `existing transaction does not automatically show amount input`() {
        assertFalse(
            shouldAutoShowAmountModal(
                isNewTransaction = false,
                editorReady = true,
            )
        )
    }
}
