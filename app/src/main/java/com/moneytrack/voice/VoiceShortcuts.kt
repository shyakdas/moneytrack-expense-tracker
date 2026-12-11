// Copyright (c) 2026 shyakdas

package com.moneytrack.voice

import android.content.Context
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.moneytrack.R

/**
 * Publishes the "Voice add" app shortcut, shown when the app icon is long-pressed. It is added in code rather than
 * in shortcuts.xml so it points at the right app on both the dev and prod builds.
 */
object VoiceShortcuts {
    private const val SHORTCUT_ID = "voice_add"

    fun publish(context: Context) {
        val shortcut = ShortcutInfoCompat.Builder(context, SHORTCUT_ID)
            .setShortLabel(context.getString(R.string.voice_shortcut_short_label))
            .setLongLabel(context.getString(R.string.voice_tile_label))
            .setIcon(IconCompat.createWithResource(context, R.drawable.ic_voice_shortcut))
            .setIntent(VoiceCaptureActivity.intent(context))
            .build()
        // A launcher that refuses shortcuts must not stop the app from starting.
        runCatching { ShortcutManagerCompat.pushDynamicShortcut(context, shortcut) }
    }
}
