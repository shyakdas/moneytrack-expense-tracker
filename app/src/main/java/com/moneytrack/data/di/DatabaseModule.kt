// Copyright (c) 2026 shyakdas

package com.moneytrack.data.di

import android.content.Context
import androidx.room.Room
import com.moneytrack.data.local.db.MIGRATION_8_9
import com.moneytrack.data.local.db.MoneyTrackDatabase
import com.moneytrack.data.local.db.dao.BudgetDao
import com.moneytrack.data.local.db.dao.CategoryDao
import com.moneytrack.data.local.db.dao.CurrencyPreferenceDao
import com.moneytrack.data.local.db.dao.RecurringExpenseDao
import com.moneytrack.data.local.db.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val DATABASE_NAME = "moneytrack.db"

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideMoneyTrackDatabase(
        @ApplicationContext context: Context,
    ): MoneyTrackDatabase = Room.databaseBuilder(
        context,
        MoneyTrackDatabase::class.java,
        DATABASE_NAME,
    )
        .addMigrations(MIGRATION_8_9)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    fun provideTransactionDao(
        database: MoneyTrackDatabase,
    ): TransactionDao = database.transactionDao()

    @Provides
    fun provideBudgetDao(
        database: MoneyTrackDatabase,
    ): BudgetDao = database.budgetDao()

    @Provides
    fun provideCategoryDao(
        database: MoneyTrackDatabase,
    ): CategoryDao = database.categoryDao()

    @Provides
    fun provideCurrencyPreferenceDao(
        database: MoneyTrackDatabase,
    ): CurrencyPreferenceDao = database.currencyPreferenceDao()

    @Provides
    fun provideRecurringExpenseDao(
        database: MoneyTrackDatabase,
    ): RecurringExpenseDao = database.recurringExpenseDao()
}
