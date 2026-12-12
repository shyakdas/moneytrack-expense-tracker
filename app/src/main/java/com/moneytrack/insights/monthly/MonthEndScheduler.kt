// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.monthly

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * Wakes the app on the morning of the 1st of each month, so last month's statement is made even if the app isn't
 * opened. The time doesn't need to be exact, so it uses an inexact alarm that needs no special permission.
 */
object MonthEndScheduler {

    fun schedule(context: Context, nowEpochMillis: Long = System.currentTimeMillis()) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextRunAt(nowEpochMillis), pendingIntent(context))
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(pendingIntent(context))
    }

    /** 9 AM on the 1st of next month, on the phone's clock. */
    fun nextRunAt(nowEpochMillis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = nowEpochMillis
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, RUN_HOUR)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.MONTH, 1)
    }.timeInMillis

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, MonthEndReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private const val RUN_HOUR = 9
    private const val REQUEST_CODE = 7_200
}
