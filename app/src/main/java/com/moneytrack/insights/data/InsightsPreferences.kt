// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.moneytrack.data.local.appDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** The switches for the smart features and for what the app shares, as the user set them in Settings. */
data class InsightsSettings(
    val budgetWarnings: Boolean = true,
    val monthlySummary: Boolean = true,
    val paymentAlerts: Boolean = false,
    val usageData: Boolean = true,
    val crashReports: Boolean = true,
)

/** The monthly summary the app made last, and whether the user closed its card on Home. */
data class SummaryState(
    val monthKey: String?,
    val isDismissed: Boolean,
)

interface InsightsSettingsRepository {
    val settings: Flow<InsightsSettings>
    val summary: Flow<SummaryState>

    suspend fun setBudgetWarnings(enabled: Boolean)
    suspend fun setMonthlySummary(enabled: Boolean)
    suspend fun setPaymentAlerts(enabled: Boolean)
    suspend fun setUsageData(enabled: Boolean)
    suspend fun setCrashReports(enabled: Boolean)

    /** Records [key] as sent and returns true, or returns false when it was already sent. */
    suspend fun markWarningSent(key: String): Boolean

    suspend fun setLatestSummary(monthKey: String)
    suspend fun dismissSummary()
}

@Singleton
class InsightsPreferences @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : InsightsSettingsRepository {

    override val settings: Flow<InsightsSettings> = context.appDataStore.data.map { preferences ->
        InsightsSettings(
            budgetWarnings = preferences[BUDGET_WARNINGS] ?: true,
            monthlySummary = preferences[MONTHLY_SUMMARY] ?: true,
            paymentAlerts = preferences[PAYMENT_ALERTS] ?: false,
            usageData = preferences[USAGE_DATA] ?: true,
            crashReports = preferences[CRASH_REPORTS] ?: true,
        )
    }

    override val summary: Flow<SummaryState> = context.appDataStore.data.map { preferences ->
        SummaryState(
            monthKey = preferences[SUMMARY_MONTH],
            isDismissed = preferences[SUMMARY_DISMISSED] ?: false,
        )
    }

    override suspend fun setBudgetWarnings(enabled: Boolean) = set(BUDGET_WARNINGS, enabled)

    override suspend fun setMonthlySummary(enabled: Boolean) = set(MONTHLY_SUMMARY, enabled)

    override suspend fun setPaymentAlerts(enabled: Boolean) = set(PAYMENT_ALERTS, enabled)

    override suspend fun setUsageData(enabled: Boolean) = set(USAGE_DATA, enabled)

    override suspend fun setCrashReports(enabled: Boolean) = set(CRASH_REPORTS, enabled)

    override suspend fun markWarningSent(key: String): Boolean {
        if (key in context.appDataStore.data.first()[SENT_WARNINGS].orEmpty()) return false
        var added = false
        context.appDataStore.edit { preferences ->
            val sent = preferences[SENT_WARNINGS].orEmpty()
            if (key !in sent) {
                // Keys start with their month, so only this month's are kept.
                val month = key.substringBefore(KEY_SEPARATOR)
                preferences[SENT_WARNINGS] = sent.filter { it.startsWith(month) }.toSet() + key
                added = true
            }
        }
        return added
    }

    override suspend fun setLatestSummary(monthKey: String) {
        context.appDataStore.edit { preferences ->
            if (preferences[SUMMARY_MONTH] != monthKey) {
                preferences[SUMMARY_MONTH] = monthKey
                preferences[SUMMARY_DISMISSED] = false
            }
        }
    }

    override suspend fun dismissSummary() = set(SUMMARY_DISMISSED, true)

    private suspend fun set(
        key: Preferences.Key<Boolean>,
        value: Boolean,
    ) {
        context.appDataStore.edit { preferences -> preferences[key] = value }
    }

    companion object {
        /** Separates a warning key's month from the rest, as in "2026-12|pace". */
        const val KEY_SEPARATOR = "|"

        private val BUDGET_WARNINGS = booleanPreferencesKey("insights_budget_warnings")
        private val MONTHLY_SUMMARY = booleanPreferencesKey("insights_monthly_summary")
        private val PAYMENT_ALERTS = booleanPreferencesKey("insights_payment_alerts")
        private val USAGE_DATA = booleanPreferencesKey("privacy_usage_data")
        private val CRASH_REPORTS = booleanPreferencesKey("privacy_crash_reports")
        private val SENT_WARNINGS = stringSetPreferencesKey("insights_sent_warnings")
        private val SUMMARY_MONTH = stringPreferencesKey("insights_summary_month")
        private val SUMMARY_DISMISSED = booleanPreferencesKey("insights_summary_dismissed")
    }
}
