package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VakilLightColorScheme = lightColorScheme(
    primary = VakilNavy,
    onPrimary = Color.White,
    primaryContainer = VakilSapphireSoft,
    onPrimaryContainer = VakilNavy,
    secondary = VakilGold,
    onSecondary = VakilOnGold,
    secondaryContainer = VakilGoldContainer,
    onSecondaryContainer = VakilOnGold,
    tertiary = VakilSapphire,
    onTertiary = Color.White,
    tertiaryContainer = VakilEmeraldSoft,
    onTertiaryContainer = VakilEmerald,
    background = VakilPorcelain,
    onBackground = VakilTextPrimary,
    surface = VakilSurfaceWhite,
    onSurface = VakilTextPrimary,
    surfaceVariant = VakilSurfaceTint,
    onSurfaceVariant = VakilTextSecondary,
    outline = VakilOutline,
    outlineVariant = Color(0xFFE3EBF5),
    error = VakilCrimson,
    onError = Color.White,
    errorContainer = VakilCrimsonSoft,
    onErrorContainer = VakilCrimson
)

private val VakilDarkColorScheme = darkColorScheme(
    primary = VakilGold,
    onPrimary = VakilOnGold,
    primaryContainer = VakilNavyLight,
    onPrimaryContainer = Color.White,
    secondary = VakilSapphireSoft,
    onSecondary = VakilNavyDark,
    secondaryContainer = Color(0xFF2C2610),
    onSecondaryContainer = VakilGold,
    tertiary = Color(0xFF60A5FA),
    onTertiary = VakilNavyDark,
    tertiaryContainer = Color(0xFF0A3327),
    onTertiaryContainer = Color(0xFF6EE7B7),
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1D3554),
    error = Color(0xFFF87171),
    onError = Color(0xFF3F0B0B),
    errorContainer = Color(0xFF451414),
    onErrorContainer = Color(0xFFFCA5A5)
)

val VakilShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VakilsearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VakilDarkColorScheme else VakilLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = VakilTypography,
        shapes = VakilShapes,
        content = content
    )
}
