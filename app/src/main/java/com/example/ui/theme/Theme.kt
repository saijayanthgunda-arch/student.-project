package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandRedDark,
    secondary = BrandYellowDark,
    tertiary = BrandYellowDark,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = DarkOnPrimary,
    onSecondary = DarkOnSecondary,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFB0B0B0),
    primaryContainer = BrandRedDark.copy(alpha = 0.15f),
    onPrimaryContainer = BrandRedDark,
    secondaryContainer = Color(0xFF2C2C2C),
    onSecondaryContainer = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = BrandRed,
    secondary = BrandDarkGray,
    tertiary = BrandYellow,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = LightOnPrimary,
    onSecondary = LightOnSecondary,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    primaryContainer = BrandRed.copy(alpha = 0.1f),
    onPrimaryContainer = BrandRed,
    secondaryContainer = Slate100,
    onSecondaryContainer = BrandDarkGray
)

@Composable
fun MyApplicationTheme(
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
