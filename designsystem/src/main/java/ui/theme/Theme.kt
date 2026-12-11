// Copyright (c) 2026 shyakdas

package ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// --------------------
// Material Light Scheme (INTERNAL)
// --------------------
internal val LightColorScheme = lightColorScheme(
    primary = CalmPrimaryLight,
    onPrimary = CalmSurfaceLight,
    primaryContainer = CalmPrimarySoftLight,
    onPrimaryContainer = CalmPrimaryLight,

    secondary = CalmIncomeLight,
    onSecondary = CalmSurfaceLight,
    secondaryContainer = CalmIncomeSoftLight,
    onSecondaryContainer = CalmIncomeLight,

    tertiary = CalmPrimaryLight,
    onTertiary = CalmSurfaceLight,
    tertiaryContainer = CalmPrimarySoftLight,
    onTertiaryContainer = CalmPrimaryLight,

    background = CalmBgLight,
    onBackground = CalmTextLight,

    surface = CalmSurfaceLight,
    onSurface = CalmTextLight,

    surfaceVariant = CalmSurfaceMutedLight,
    onSurfaceVariant = CalmTextSecondaryLight,
    surfaceContainerLow = CalmSurfaceLight,
    surfaceContainer = CalmSurfaceLight,
    surfaceContainerHigh = CalmSurfaceLight,

    outline = CalmBorderLight,
    outlineVariant = CalmBorderLight,

    error = CalmExpenseLight,
    onError = CalmSurfaceLight,
    errorContainer = CalmExpenseSoftLight,
    onErrorContainer = CalmExpenseLight,
)

// --------------------
// Material Dark Scheme (INTERNAL)
// --------------------
internal val DarkColorScheme = darkColorScheme(
    primary = CalmPrimaryDark,
    onPrimary = CalmOnPrimaryDark,
    primaryContainer = CalmPrimarySoftDark,
    onPrimaryContainer = CalmPrimaryDark,

    secondary = CalmIncomeDark,
    onSecondary = CalmBgDark,
    secondaryContainer = CalmIncomeSoftDark,
    onSecondaryContainer = CalmIncomeDark,

    tertiary = CalmPrimaryDark,
    onTertiary = CalmOnPrimaryDark,
    tertiaryContainer = CalmPrimarySoftDark,
    onTertiaryContainer = CalmPrimaryDark,

    background = CalmBgDark,
    onBackground = CalmTextDark,

    surface = CalmSurfaceDark,
    onSurface = CalmTextDark,

    surfaceVariant = CalmSurfaceMutedDark,
    onSurfaceVariant = CalmTextSecondaryDark,
    surfaceContainerLow = CalmSurfaceDark,
    surfaceContainer = CalmSurfaceDark,
    surfaceContainerHigh = CalmSurfaceMutedDark,

    outline = CalmBorderDark,
    outlineVariant = CalmBorderDark,

    error = CalmExpenseDark,
    onError = CalmBgDark,
    errorContainer = CalmExpenseSoftDark,
    onErrorContainer = CalmExpenseDark,
)

internal val DarkAppColors = AppColors(
    primary = CalmPrimaryDark,
    onPrimary = CalmOnPrimaryDark,
    primaryContainer = CalmPrimarySoftDark,
    onPrimaryContainer = CalmPrimaryDark,
    background = CalmBgDark,
    onBackground = CalmTextDark,
    surface = CalmSurfaceDark,
    onSurface = CalmTextDark,
    surfaceVariant = CalmSurfaceMutedDark,
    onSurfaceVariant = CalmTextSecondaryDark,
    outline = CalmBorderDark,
    success = CalmIncomeDark,
    onSuccess = CalmBgDark,
    successContainer = CalmIncomeSoftDark,
    warning = CalmWarningDark,
    onWarning = CalmBgDark,
    warningContainer = CalmWarningSoftDark,
    error = CalmExpenseDark,
    errorContainer = CalmExpenseSoftDark,
    primaryGradientStart = CalmButtonGradientStartDark,
    primaryGradientEnd = CalmButtonGradientEndDark,
    onPrimaryGradient = CalmOnButtonGradient,
    voiceGradientStart = CalmVoiceGradientStartDark,
    voiceGradientEnd = CalmVoiceGradientEndDark,
)

internal val LightAppColors = AppColors(
    primary = CalmPrimaryLight,
    onPrimary = CalmSurfaceLight,
    primaryContainer = CalmPrimarySoftLight,
    onPrimaryContainer = CalmPrimaryLight,
    background = CalmBgLight,
    onBackground = CalmTextLight,
    surface = CalmSurfaceLight,
    onSurface = CalmTextLight,
    surfaceVariant = CalmSurfaceMutedLight,
    onSurfaceVariant = CalmTextSecondaryLight,
    outline = CalmBorderLight,
    success = CalmIncomeLight,
    onSuccess = CalmSurfaceLight,
    successContainer = CalmIncomeSoftLight,
    warning = CalmWarningLight,
    onWarning = CalmTextLight,
    warningContainer = CalmWarningSoftLight,
    error = CalmExpenseLight,
    errorContainer = CalmExpenseSoftLight,
    primaryGradientStart = CalmButtonGradientStartLight,
    primaryGradientEnd = CalmButtonGradientEndLight,
    onPrimaryGradient = CalmOnButtonGradient,
    voiceGradientStart = CalmVoiceGradientStartLight,
    voiceGradientEnd = CalmVoiceGradientEndLight,
)

@Composable
fun MoneyTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    val materialScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalAppColors provides appColors
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = Typography,
            shapes = MoneyTrackShapes,
            content = content
        )
    }
}
