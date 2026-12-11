// Copyright (c) 2026 shyakdas

package ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,

    val background: Color,
    val onBackground: Color,

    val surface: Color,
    val onSurface: Color,

    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,

    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val error: Color,

    /** Soft red background used behind destructive icons and buttons. */
    val errorContainer: Color = error.copy(alpha = 0.12f),

    /** Two stops for the primary button gradient. The only gradient in the app. */
    val primaryGradientStart: Color = primary,
    val primaryGradientEnd: Color = primary,
    /** Text and icons placed on [primaryGradient]. */
    val onPrimaryGradient: Color = onPrimary,
) {
    val primaryGradient: Brush
        get() = Brush.horizontalGradient(listOf(primaryGradientStart, primaryGradientEnd))

    /** Amount colors: expenses stay neutral, only income gets color. */
    val expense: Color get() = onSurface
    val income: Color get() = success
}

val LocalAppColors = staticCompositionLocalOf<AppColors> {
    error("AppColors not provided")
}
