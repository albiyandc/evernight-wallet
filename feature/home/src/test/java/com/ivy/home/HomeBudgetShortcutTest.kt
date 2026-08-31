package com.ivy.home

import com.ivy.navigation.BudgetScreen
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeBudgetShortcutTest {
    @Test
    fun `home budget shortcut opens budget screen`() {
        assertEquals(BudgetScreen, budgetShortcutDestination())
    }
}
