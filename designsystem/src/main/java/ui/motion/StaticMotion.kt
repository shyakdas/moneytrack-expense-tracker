// Copyright (c) 2026 shyakdas

package ui.motion

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView

/**
 * True when motion should be skipped and content shown in its final state:
 * Compose previews, screenshot tests (rendered in edit mode), and devices where
 * the user turned animations off in accessibility settings.
 */
@Composable
@ReadOnlyComposable
fun isMotionReduced(): Boolean {
    if (LocalInspectionMode.current || LocalView.current.isInEditMode) return true
    val resolver = LocalContext.current.contentResolver
    val scale = runCatching {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    return scale == 0f
}
