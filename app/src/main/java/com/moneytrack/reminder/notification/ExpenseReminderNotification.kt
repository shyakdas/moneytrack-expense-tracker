// Copyright (c) 2026 shyakdas

package com.moneytrack.reminder.notification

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
import com.moneytrack.voice.VoiceCaptureActivity

object ExpenseReminderNotification {
    const val CHANNEL_ID = "expense_reminders"
    private const val CHANNEL_NAME = "Expense reminders"
    private const val CHANNEL_DESCRIPTION = "Daily reminders to add your expenses"
    private const val DEFAULT_TITLE = "Expense reminder"
    private const val DEFAULT_BODY = "Add your expenses in MoneyTrack."

    /** Keeps the voice button's pending intent apart from the tap intent of the same reminder. */
    private const val VOICE_ACTION_REQUEST_OFFSET = 10_000

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = CHANNEL_DESCRIPTION
        }
        manager.createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun show(
        context: Context,
        notificationId: Int,
        message: String?,
    ) {
        ensureChannel(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        if (!hasNotificationPermission(context)) return

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        // A mic button on the reminder that opens voice entry straight away, like the widget and the tile.
        val voicePendingIntent = PendingIntent.getActivity(
            context,
            VOICE_ACTION_REQUEST_OFFSET + notificationId,
            VoiceCaptureActivity.intent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(DEFAULT_TITLE)
            .setContentText(message?.takeIf { it.isNotBlank() } ?: DEFAULT_BODY)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_voice_mic,
                context.getString(R.string.voice_mic_content_desc),
                voicePendingIntent,
            )
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }
}
