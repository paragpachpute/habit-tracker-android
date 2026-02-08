package com.build.habit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MintGreenDark,
    onPrimary = TextOnPrimary,
    primaryContainer = MintGreenLight,
    onPrimaryContainer = TextPrimary,

    secondary = SoftPeach,
    onSecondary = TextOnPrimary,
    secondaryContainer = SoftPeachLight,
    onSecondaryContainer = TextPrimary,

    tertiary = PaleLavender,
    onTertiary = TextOnPrimary,
    tertiaryContainer = PaleLavenderLight,
    onTertiaryContainer = TextPrimary,

    background = BackgroundCream,
    onBackground = TextPrimary,

    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = MintGreenLight,
    onSurfaceVariant = TextSecondary,

    error = ErrorRed,
    onError = TextOnPrimary,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMintGreen,
    onPrimary = DarkTextOnPrimary,
    primaryContainer = DarkMintGreenLight,
    onPrimaryContainer = DarkTextPrimary,

    secondary = DarkSoftPeach,
    onSecondary = DarkTextOnPrimary,
    secondaryContainer = DarkSoftPeachLight,
    onSecondaryContainer = DarkTextPrimary,

    tertiary = DarkPaleLavender,
    onTertiary = DarkTextOnPrimary,
    tertiaryContainer = DarkPaleLavenderLight,
    onTertiaryContainer = DarkTextPrimary,

    background = DarkBackground,
    onBackground = DarkTextPrimary,

    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,

    error = DarkErrorRed,
    onError = DarkTextOnPrimary,
)

@Composable
fun HabitFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
