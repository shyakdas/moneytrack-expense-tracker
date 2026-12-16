// Copyright (c) 2026 shyakdas

package com.moneytrack

import android.app.Application
import com.moneytrack.crash.FirebaseCrashReporter
import com.moneytrack.expense.scheduler.RecurringExpenseRescheduler
import com.moneytrack.insights.InsightsStarter
import com.moneytrack.reminder.notification.ExpenseReminderNotification
import com.moneytrack.reminder.notification.ExpenseReminderScheduler
import com.moneytrack.review.data.PlayReviewPrompter
import com.moneytrack.voice.VoiceShortcuts
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MoneyTrackApp : Application() {

    @Inject
    lateinit var recurringExpenseRescheduler: RecurringExpenseRescheduler

    @Inject
    lateinit var insightsStarter: InsightsStarter

    @Inject
    lateinit var playReviewPrompter: PlayReviewPrompter

    override fun onCreate() {
        super.onCreate()
        FirebaseCrashReporter.setBuildKeys(
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            buildType = BuildConfig.BUILD_TYPE,
            environment = BuildConfig.ENVIRONMENT,
        )
        ExpenseReminderNotification.ensureChannel(this)
        ExpenseReminderScheduler.scheduleAll(this)
        recurringExpenseRescheduler.rescheduleAll(this)
        VoiceShortcuts.publish(this)
        insightsStarter.start()
        // The review sheet needs the Activity on screen, so the prompter follows whichever one is resumed.
        registerActivityLifecycleCallbacks(playReviewPrompter)
    }
}
