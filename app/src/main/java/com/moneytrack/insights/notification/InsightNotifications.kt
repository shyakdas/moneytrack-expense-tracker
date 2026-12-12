// Copyright (c) 2026 shyakdas

package com.moneytrack.insights.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.moneytrack.MainActivity
import com.moneytrack.R

/** The notifications the smart features send: budget warnings, the monthly summary and new payment drafts. */
object InsightNotifications {
    const val BUDGET_CHANNEL_ID = "budget_alerts"
    const val SUMMARY_CHANNEL_ID = "monthly_summary"
    const val DRAFTS_CHANNEL_ID = "payment_drafts"

    const val SUMMARY_NOTIFICATION_ID = 7_001
    const val DRAFTS_NOTIFICATION_ID = 7_002
    private const val BUDGET_NOTIFICATION_BASE = 7_100

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        listOf(
            Triple(BUDGET_CHANNEL_ID, R.string.channel_budget_alerts, R.string.channel_budget_alerts_desc),
            Triple(SUMMARY_CHANNEL_ID, R.string.channel_monthly_summary, R.string.channel_monthly_summary_desc),
            Triple(DRAFTS_CHANNEL_ID, R.string.channel_payment_drafts, R.string.channel_payment_drafts_desc),
        ).forEach { (id, name, description) ->
            val channel = NotificationChannel(id, context.getString(name), NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = context.getString(description)
            manager.createNotificationChannel(channel)
        }
    }

    /** A budget warning. Each warning key gets its own id, so a category warning doesn't replace the pace one. */
    fun showBudgetWarning(
        context: Context,
        key: String,
        title: String,
        body: String,
    ) = show(context, BUDGET_CHANNEL_ID, BUDGET_NOTIFICATION_BASE + (key.hashCode() and BUDGET_ID_MASK), title, body)

    fun showSummary(
        context: Context,
        title: String,
        body: String,
    ) = show(context, SUMMARY_CHANNEL_ID, SUMMARY_NOTIFICATION_ID, title, body)

    fun showDrafts(
        context: Context,
        title: String,
        body: String,
    ) = show(context, DRAFTS_CHANNEL_ID, DRAFTS_NOTIFICATION_ID, title, body)

    @SuppressLint("MissingPermission")
    private fun show(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
    ) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun canNotify(context: Context): Boolean {
        val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permitted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private const val BUDGET_ID_MASK = 0x3F
}
