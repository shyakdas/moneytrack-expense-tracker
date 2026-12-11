// Copyright (c) 2026 shyakdas

package com.moneytrack.voice

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.moneytrack.R

/** Home screen widget with one button that opens voice entry. It never shows amounts or balances. */
class VoiceWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE,
            VoiceCaptureActivity.intent(context),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val views = RemoteViews(context.packageName, R.layout.widget_voice_entry).apply {
            setOnClickPendingIntent(R.id.voice_widget_root, pendingIntent)
        }
        appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
    }

    private companion object {
        const val REQUEST_CODE = 42
    }
}
