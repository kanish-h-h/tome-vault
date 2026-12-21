package com.tomevault.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TomeVaultColors = darkColorScheme(
    primary = Gold,
    onPrimary = Background,
    secondary = Red,
    onSecondary = TextPrimary,
    tertiary = Gold,
    background = Background,
    onBackground = TextPrimary,
    surface = Panel,
    onSurface = TextPrimary,
    surfaceVariant = PanelRaised,
    onSurfaceVariant = TextDim,
    outline = Line
)

@Composable
fun TomeVaultTheme(content: @Composable () -> Unit) {
    // The app is intentionally dark-only; isSystemInDarkTheme is respected by ignoring it.
    isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = TomeVaultColors,
        typography = TomeVaultTypography,
        content = content
    )
}
