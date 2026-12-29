package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val YilmazLightColorScheme = lightColorScheme(
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDEDEF),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFF000000),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = YilmazSurfaceVariant,
    onSecondaryContainer = Color(0xFF000000),
    tertiary = BlockGreen,
    onTertiary = Color.White,
    background = YilmazCanvas,
    onBackground = YilmazInk,
    surface = YilmazSurface,
    onSurface = YilmazInk,
    surfaceVariant = YilmazSurfaceVariant,
    onSurfaceVariant = YilmazInkMuted,
    outline = YilmazOutline,
    outlineVariant = Color(0xFFD6D6DE),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val YilmazDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1E1E22),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFF000000),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF000000),
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF26262C),
    error = Color(0xFFF87171),
    onError = Color(0xFF000000)
)

@Composable
fun YilmazTytTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) YilmazDarkColorScheme else YilmazLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
