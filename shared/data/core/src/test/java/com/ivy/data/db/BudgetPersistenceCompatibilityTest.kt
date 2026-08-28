package com.ivy.data.db

import com.ivy.base.di.KotlinxSerializationModule
import com.ivy.data.db.entity.BudgetEntity
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import org.junit.Test
import java.util.UUID

class BudgetPersistenceCompatibilityTest {

    private val json = KotlinxSerializationModule.provideJson()

    @Test
    fun `old backup budget defaults to monthly-only target`() {
        val decoded = json.decodeFromString<BudgetEntity>(oldBudgetJson())

        decoded.weeklyAmount shouldBe null
    }

    @Test
    fun `new weekly target survives JSON round trip`() {
        val budget = BudgetEntity(
            name = "Food",
            amount = 1_000.0,
            weeklyAmount = 250.0,
            categoryIdsSerialized = null,
            accountIdsSerialized = null,
            orderId = 0.0
        )

        val encoded = json.encodeToString(budget)
        encoded shouldContain "\"weeklyAmount\":250.0"
        json.decodeFromString<BudgetEntity>(encoded).weeklyAmount shouldBe 250.0
    }

    private fun oldBudgetJson(): String = """
        {
          "name":"Food",
          "amount":1000.0,
          "categoryIdsSerialized":null,
          "accountIdsSerialized":null,
          "orderId":0.0,
          "id":"${UUID.randomUUID()}"
        }
    """.trimIndent()
}
