package com.ivy.data.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private const val FromVersion = 130
private const val ToVersion = 131

class MigrationBudgetWeeklyAmount : Migration(FromVersion, ToVersion) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE budgets ADD COLUMN weeklyAmount REAL DEFAULT NULL")
    }
}
