package com.ivy.data.db

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ivy.data.db.migration.Migration130to131_BudgetWeeklyAmount
import io.kotest.matchers.shouldBe
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration130to131Test {

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        IvyRoomDatabase::class.java,
        listOf(IvyRoomDatabase.DeleteSEMigration()),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun addsNullableWeeklyTargetWithoutBackfillingOldBudgets() {
        helper.createDatabase(TestDb, 130).apply {
            execSQL(
                """
                INSERT INTO budgets (
                    name, amount, categoryIdsSerialized, accountIdsSerialized,
                    isSynced, isDeleted, orderId, id
                ) VALUES ('Food', 1000.0, NULL, NULL, 0, 0, 0.0, 'legacy-budget')
                """.trimIndent()
            )
            close()
        }

        val newDb = helper.runMigrationsAndValidate(
            TestDb,
            131,
            true,
            Migration130to131_BudgetWeeklyAmount()
        )

        newDb.query("PRAGMA table_info(budgets)").use { cursor ->
            val weeklyColumnIndex = cursor.getColumnIndexOrThrow("name")
            var foundWeeklyColumn = false
            while (cursor.moveToNext()) {
                if (cursor.getString(weeklyColumnIndex) == "weeklyAmount") {
                    foundWeeklyColumn = true
                    cursor.getInt(cursor.getColumnIndexOrThrow("notnull")) shouldBe 0
                    cursor.getString(cursor.getColumnIndexOrThrow("dflt_value")) shouldBe "NULL"
                }
            }
            foundWeeklyColumn shouldBe true
        }

        newDb.query("SELECT weeklyAmount FROM budgets WHERE id = 'legacy-budget'").use { cursor ->
            cursor.moveToFirst() shouldBe true
            cursor.isNull(0) shouldBe true
        }
        newDb.close()
    }

    companion object {
        private const val TestDb = "budget-migration-test"
    }
}
