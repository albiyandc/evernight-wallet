package com.ivy.budgets

import androidx.compose.runtime.Composable
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import com.ivy.base.legacy.Theme
import com.ivy.legacy.IvyWalletPreview
import com.ivy.legacy.datamodel.Account
import com.ivy.legacy.datamodel.Budget
import com.ivy.ui.testing.PaparazziScreenshotTest
import com.ivy.ui.testing.PaparazziTheme
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(TestParameterInjector::class)
class BudgetScreenPaparazziTest(
    @TestParameter
    private val theme: PaparazziTheme,
) : PaparazziScreenshotTest() {
    @Test
    fun `snapshot monthly budget with weekly pacing`() {
        snapshot(theme) {
            BudgetScreenUiTest(theme == PaparazziTheme.Dark)
        }
    }

    @Test
    fun `snapshot budget modal with account filters`() {
        snapshot(theme) {
            BudgetModalUiTest(theme == PaparazziTheme.Dark)
        }
    }
}

@Composable
private fun BudgetModalUiTest(isDark: Boolean) {
    val theme = if (isDark) Theme.DARK else Theme.LIGHT
    val dailyWalletId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    val emergencyFundId = UUID.fromString("00000000-0000-0000-0000-000000000002")
    IvyWalletPreview(theme = theme) {
        BudgetModal(
            modal = BudgetModalData(
                budget = Budget(
                    name = "Meals from daily wallet",
                    amount = 1_000_000.0,
                    categoryIdsSerialized = null,
                    accountIdsSerialized = Budget.serialize(listOf(dailyWalletId)),
                    orderId = 0.0,
                ),
                baseCurrency = "IDR",
                categories = emptyList(),
                accounts = listOf(
                    Account(
                        name = "Dompet Harian",
                        color = 0xFF00A88F.toInt(),
                        icon = "cash",
                        orderNum = 0.0,
                        id = dailyWalletId,
                    ),
                    Account(
                        name = "Dana Darurat",
                        color = 0xFF6E6E78.toInt(),
                        icon = "bank",
                        orderNum = 1.0,
                        id = emergencyFundId,
                    ),
                ),
            ),
            onCreate = {},
            onEdit = {},
            onDelete = {},
            dismiss = {},
        )
    }
}
