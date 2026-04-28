package com.example.ft.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AccentRed,
    onPrimary = White,
    primaryContainer = AccentRedLight,
    secondary = AccentOrange,
    onSecondary = White,
    secondaryContainer = AccentOrangeLight,
    background = Background,
    surface = Surface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = Divider,
    error = NegativeRed,
    surfaceVariant = ChipBackground,
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentRed,
    onPrimary = White,
    primaryContainer = AccentRedLight,
    secondary = AccentOrange,
    onSecondary = White,
    secondaryContainer = AccentOrangeLight,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    outline = DarkDivider,
    error = NegativeRed,
    surfaceVariant = DarkSurfaceVariant,
)

@Composable
fun JsolutionsTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}