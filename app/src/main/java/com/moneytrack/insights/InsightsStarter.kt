// Copyright (c) 2026 shyakdas

package com.moneytrack.insights

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.moneytrack.crash.FirebaseCrashReporter
import com.moneytrack.insights.budget.BudgetWarningChecker
import com.moneytrack.insights.data.InsightsSettingsRepository
import com.moneytrack.insights.monthly.MonthEndScheduler
import com.moneytrack.insights.monthly.MonthlyStatementGenerator
import com.moneytrack.insights.notification.InsightNotifications
import com.moneytrack.performance.PerformanceMonitor
import com.moneytrack.transaction.domain.repository.TransactionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Starts the work that runs in the background while the app is alive: the Analytics and Crashlytics switches, the
 * budget check after each change, and the catch-up for monthly statements.
 */
@Singleton
class InsightsStarter @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settingsRepository: InsightsSettingsRepository,
    private val transactionRepository: TransactionRepository,
    private val budgetWarningChecker: BudgetWarningChecker,
    private val statementGenerator: MonthlyStatementGenerator,
    private val performance: PerformanceMonitor,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start() {
        InsightNotifications.ensureChannels(context)
        scope.launch { applyTelemetrySwitches() }
        scope.launch {
            runCatching { statementGenerator.catchUp() }
                .onFailure { FirebaseCrashReporter.recordNonFatal(it, where = "statements_catch_up") }
            MonthEndScheduler.schedule(context)
        }
        scope.launch {
            // Skips the first list, which is what was already there when the app started.
            transactionRepository.observeTransactions().drop(1).collectLatest {
                delay(CHECK_DELAY_MILLIS)
                runCatching { budgetWarningChecker.check() }
                    .onFailure { FirebaseCrashReporter.recordNonFatal(it, where = "budget_warning_check") }
            }
        }
    }

    private suspend fun applyTelemetrySwitches() {
        settingsRepository.settings
            .map { it.usageData to it.crashReports }
            .distinctUntilChanged()
            .collect { (usageData, crashReports) ->
                runCatching { FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(usageData) }
                runCatching { FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = crashReports }
                // Performance traces are usage data too, so they follow the same switch.
                performance.setCollectionEnabled(usageData)
            }
    }

    private companion object {
        const val CHECK_DELAY_MILLIS = 1_500L
    }
}
