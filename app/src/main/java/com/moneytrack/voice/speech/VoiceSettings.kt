// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.speech

import android.content.Context
import android.os.Build
import androidx.core.content.edit
import com.moneytrack.voice.parser.VoiceLanguage
import java.util.Locale

/** Small on-device settings for voice entry: the language to listen in and which tips were shown. */
class VoiceSettings(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** True when the phone can work out the spoken language by itself (Android 14 and later). */
    val canDetectLanguage: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    /**
     * The language to listen in, or null to let the phone detect it. Older phones can't detect the language, so
     * they start with the phone's language when it is Hindi, Bengali or Kannada, and English otherwise.
     */
    var language: VoiceLanguage?
        get() {
            val stored = prefs.getString(KEY_LANGUAGE, null)
            val chosen = stored?.takeUnless { it == AUTO }?.let(VoiceLanguage::fromTag)
            return when {
                chosen != null -> chosen
                canDetectLanguage -> null
                else -> VoiceLanguage.fromTag(Locale.getDefault().language) ?: VoiceLanguage.ENGLISH
            }
        }
        set(value) = prefs.edit { putString(KEY_LANGUAGE, value?.tag ?: AUTO) }

    var hasSeenTileOffer: Boolean
        get() = prefs.getBoolean(KEY_TILE_OFFER_SEEN, false)
        set(value) = prefs.edit { putBoolean(KEY_TILE_OFFER_SEEN, value) }

    private companion object {
        const val PREFS_NAME = "moneytrack_voice"
        const val KEY_LANGUAGE = "language"
        const val KEY_TILE_OFFER_SEEN = "tile_offer_seen"
        const val AUTO = "auto"
    }
}
