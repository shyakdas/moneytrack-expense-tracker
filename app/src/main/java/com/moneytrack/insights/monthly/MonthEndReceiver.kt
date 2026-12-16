// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.monthly

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.moneytrack.crash.FirebaseCrashReporter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Runs on the 1st of the month: makes last month's statement, then sets the alarm for next month. */
@AndroidEntryPoint
class MonthEndReceiver : BroadcastReceiver() {

    @Inject
    lateinit var statementGenerator: MonthlyStatementGenerator

    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                runCatching { statementGenerator.catchUp() }
                    .onFailure { FirebaseCrashReporter.recordNonFatal(it, where = "month_end_statements") }
            } finally {
                MonthEndScheduler.schedule(context)
                pendingResult.finish()
            }
        }
    }
}
