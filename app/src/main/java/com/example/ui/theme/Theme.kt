package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GreyColorScheme = darkColorScheme(
    primary = AccentPlay,
    secondary = TextSecondary,
    tertiary = TextMuted,
    background = DarkBg,
    surface = DarkSurface,
    onPrimary = DarkBg,
    onSecondary = TextPrimary,
    onTertiary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark-grey theme
    dynamicColor: Boolean = false, // Disable dynamic color to enforce strict grey palette
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GreyColorScheme,
        typography = Typography,
        content = content
    )
}
