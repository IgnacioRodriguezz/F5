package com.rodriguez.f5.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LightColorScheme = lightColorScheme(
    primary = Lime,
    onPrimary = Ink,
    secondary = Amber,
    onSecondary = Ink,
    error = Coral,
    onError = Ink,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceAlternate,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = Lime,
    onPrimary = Ink,
    secondary = Amber,
    onSecondary = Ink,
    error = Coral,
    onError = Ink,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceAlternate,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline
)


private val LocalF5Colors = staticCompositionLocalOf { darkF5Colors }

@Composable
fun F5Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalF5Colors provides if (darkTheme) darkF5Colors else lightF5Colors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = F5Typography,
            content = content
        )
    }
}

object F5Theme {
    val colors: F5Colors
        @Composable
        @ReadOnlyComposable
        get() = LocalF5Colors.current
}
