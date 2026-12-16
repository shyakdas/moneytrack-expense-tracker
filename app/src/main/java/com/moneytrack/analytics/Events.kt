// Copyright (c) 2026 shyakdas

package com.moneytrack.analytics

/**
 * Every action event MoneyTrack sends, in one place so names and params stay as docs/analytics-events.md lists
 * them. Screen views come from the nav host instead. No value here is text the user typed: notes, category names,
 * amounts and receipt text never go out.
 */
@Suppress("TooManyFunctions")
object Events {
    // Adding and editing expenses
    fun expenseSaved(
        isEdit: Boolean,
        paymentMethod: Enum<*>?,
        hasAttachment: Boolean,
        repeats: Boolean,
        fromPaymentAlert: Boolean
    ) = AnalyticsEvent(
        "expense_saved",
        mapOf(
            "source" to if (isEdit) "edit" else "new",
            "payment_method" to AnalyticsEvent.valueOf(paymentMethod),
            "has_attachment" to hasAttachment.toString(),
            "repeats" to repeats.toString(),
            "from_payment_alert" to fromPaymentAlert.toString()
        )
    )

    fun categoryCreated(source: String) = AnalyticsEvent("category_created", mapOf("source" to source))

    fun voiceEntryUsed(filledAmount: Boolean) =
        AnalyticsEvent("voice_entry_used", mapOf("filled_amount" to filledAmount.toString()))

    fun receiptScanned(foundAmount: Boolean) =
        AnalyticsEvent("receipt_scanned", mapOf("found_amount" to foundAmount.toString()))

    fun attachmentAdded(type: Enum<*>) =
        AnalyticsEvent("attachment_added", mapOf("type" to AnalyticsEvent.valueOf(type)))

    val attachmentRemoved = AnalyticsEvent("attachment_removed")

    fun repeatSet(frequency: Enum<*>) =
        AnalyticsEvent("repeat_set", mapOf("frequency" to AnalyticsEvent.valueOf(frequency)))

    val repeatRemoved = AnalyticsEvent("repeat_removed")

    // Home and transactions
    val budgetSaved = AnalyticsEvent("budget_saved")

    fun timeRangeChanged(range: String) = AnalyticsEvent("time_range_changed", mapOf("range" to range.lowercase()))

    fun monthChanged(screen: String) = AnalyticsEvent("month_changed", mapOf("screen" to screen))

    fun transactionDeleted(source: String) = AnalyticsEvent("transaction_deleted", mapOf("source" to source))

    fun transactionSorted(sort: Enum<*>) =
        AnalyticsEvent("transaction_sorted", mapOf("sort" to AnalyticsEvent.valueOf(sort)))

    /** Only whether a category filter is on; the category's name is the user's own text. */
    fun transactionFiltered(filtered: Boolean) =
        AnalyticsEvent("transaction_filtered", mapOf("filtered" to filtered.toString()))

    fun insightDismissed(kind: String) = AnalyticsEvent("insight_dismissed", mapOf("kind" to kind))

    // Profile and export
    fun sheetOpened(sheet: String) = AnalyticsEvent("sheet_opened", mapOf("sheet" to sheet))

    val profileNameSaved = AnalyticsEvent("profile_name_saved")
    val profilePhotoChanged = AnalyticsEvent("profile_photo_changed")
    val profilePhotoRemoved = AnalyticsEvent("profile_photo_removed")
    val localDataCleared = AnalyticsEvent("local_data_cleared")

    fun exportStarted(dataType: Enum<*>, range: Enum<*>, format: Enum<*>) = AnalyticsEvent(
        "export_started",
        mapOf(
            "data_type" to AnalyticsEvent.valueOf(dataType),
            "range" to AnalyticsEvent.valueOf(range),
            "format" to AnalyticsEvent.valueOf(format)
        )
    )

    fun exportFinished(format: Enum<*>, success: Boolean) = AnalyticsEvent(
        "export_finished",
        mapOf("format" to AnalyticsEvent.valueOf(format), "result" to if (success) "success" else "failed")
    )

    // Settings
    fun themeChanged(mode: Enum<*>) = AnalyticsEvent("theme_changed", mapOf("mode" to AnalyticsEvent.valueOf(mode)))

    fun currencyChanged(currencyCode: String) =
        AnalyticsEvent("currency_changed", mapOf("currency" to currencyCode.take(CURRENCY_CODE_LENGTH).uppercase()))

    fun remindersPerDayChanged(count: Int) =
        AnalyticsEvent("reminders_per_day_changed", mapOf("count" to count.toString()))

    fun budgetWarningsToggled(enabled: Boolean) = toggled("budget_warnings_toggled", enabled)

    fun monthlySummaryToggled(enabled: Boolean) = toggled("monthly_summary_toggled", enabled)

    fun paymentAlertsToggled(enabled: Boolean) = toggled("payment_alerts_toggled", enabled)

    /** [method] is pin, biometric or none; [source] is onboarding or settings. */
    fun appLockChanged(method: String, source: String) =
        AnalyticsEvent("app_lock_changed", mapOf("method" to method, "source" to source))

    fun biometricResult(success: Boolean, source: String) = AnalyticsEvent(
        "biometric_result",
        mapOf("result" to if (success) "success" else "failed", "source" to source)
    )

    // Start, unlock and permissions
    val onboardingCompleted = AnalyticsEvent("onboarding_completed")

    fun appUnlocked(method: String) = AnalyticsEvent("app_unlocked", mapOf("method" to method))

    fun appUnlockFailed(method: String) = AnalyticsEvent("app_unlock_failed", mapOf("method" to method))

    fun notificationPermissionResult(granted: Boolean) =
        AnalyticsEvent("notification_permission_result", mapOf("granted" to granted.toString()))

    // Screens Picmorrow also reports by name
    val settingsOpened = AnalyticsEvent("settings_opened")
    val aboutOpened = AnalyticsEvent("about_opened")
    val privacyPolicyOpened = AnalyticsEvent("privacy_policy_opened")

    // Updates and announcements
    val forceUpdateShown = AnalyticsEvent("force_update_shown")
    val forceUpdateTapped = AnalyticsEvent("force_update_tapped")
    val softUpdateShown = AnalyticsEvent("soft_update_shown")
    val softUpdateAccepted = AnalyticsEvent("soft_update_accepted")
    val softUpdateLater = AnalyticsEvent("soft_update_later")
    val softUpdateRestarted = AnalyticsEvent("soft_update_restarted")

    fun announcementShown(id: String) = announcement("announcement_shown", id)

    fun announcementDismissed(id: String) = announcement("announcement_dismissed", id)

    fun announcementLinkOpened(id: String) = announcement("announcement_link_opened", id)

    fun reviewPromptRequested(savedExpenses: Int) = AnalyticsEvent(
        "review_prompt_requested",
        mapOf("saved_expenses" to AnalyticsEvent.countBucket(savedExpenses))
    )

    /** The screen events Picmorrow also sends by name, for the screens both apps have. */
    fun forScreen(screenName: String): AnalyticsEvent? = when (screenName) {
        "settings" -> settingsOpened
        "about" -> aboutOpened
        "privacy_policy", "privacy-policy" -> privacyPolicyOpened
        else -> null
    }

    private fun toggled(name: String, enabled: Boolean) = AnalyticsEvent(name, mapOf("enabled" to enabled.toString()))

    private fun announcement(name: String, id: String) = AnalyticsEvent(name, mapOf("announcement_id" to id))

    private const val CURRENCY_CODE_LENGTH = 3
}
