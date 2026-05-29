package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlueDark,
    secondary = BrandBlueSecondaryDark,
    tertiary = BrandGreenDark,
    background = BackgroundDark,
    surface = CardBackgroundDark,
    onPrimary = BackgroundDark,
    onSecondary = BackgroundDark,
    onTertiary = BackgroundDark,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    error = WarningRedDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlueLight,
    secondary = BrandBlueSecondaryLight,
    tertiary = BrandGreenLight,
    background = BackgroundLight,
    surface = CardBackgroundLight,
    onPrimary = CardBackgroundLight,
    onSecondary = CardBackgroundLight,
    onTertiary = CardBackgroundLight,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    error = WarningRed
)

@Composable
fun SmartExpenseTrackerTheme(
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
