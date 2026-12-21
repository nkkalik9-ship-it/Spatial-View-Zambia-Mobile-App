package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = ForestSecondary,
    onSecondary = Color.White,
    secondaryContainer = ForestContainer,
    background = WarmBackgroundLight,
    onBackground = InkTextLight,
    surface = WarmSurfaceLight,
    onSurface = InkTextLight,
    surfaceVariant = WarmSurfaceVariantLight,
    onSurfaceVariant = MutedTextLight,
    outline = WarmOutlineLight,
)

private val DarkColors = darkColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaDark,
    onPrimaryContainer = Color.White,
    secondary = ForestSecondary,
    onSecondary = Color.White,
    background = WarmBackgroundDark,
    onBackground = InkTextDark,
    surface = WarmSurfaceDark,
    onSurface = InkTextDark,
    surfaceVariant = WarmSurfaceVariantDark,
    onSurfaceVariant = MutedTextDark,
    outline = WarmOutlineDark,
)

@Composable
fun SpatialViewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SpatialViewTypography,
        content = content,
    )
}
