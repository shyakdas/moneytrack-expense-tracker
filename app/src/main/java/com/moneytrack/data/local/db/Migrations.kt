// Copyright (c) 2026 shyakdas

package com.moneytrack.data.local.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Version 9 adds the optional "Paid with" value to expenses and recurring expenses.
 * Existing rows keep all their data and get an empty payment method.
 */
@Suppress("MagicNumber")
val MIGRATION_8_9: Migration = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `payment_method` TEXT")
        db.execSQL("ALTER TABLE `recurring_expenses` ADD COLUMN `payment_method` TEXT")
    }
}
