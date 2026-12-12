// Copyright (c) 2026 shyakdas

package com.moneytrack.common.ui

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

/**
 * Draws the status and navigation bar icons to suit the app's own theme, not the phone's. With the phone in dark
 * mode and the app set to Light, the clock and battery would otherwise stay white on the app's light background.
 */
fun ComponentActivity.applySystemBarStyle(darkTheme: Boolean) {
    val style = if (darkTheme) {
        SystemBarStyle.dark(Color.TRANSPARENT)
    } else {
        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    }
    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
}
