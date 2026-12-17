package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GameSpaceDarkScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF001F26),
    primaryContainer = Color(0xFF003B47),
    onPrimaryContainer = Color(0xFFB3F7FF),
    secondary = EmberOrange,
    onSecondary = Color(0xFF2B0900),
    secondaryContainer = Color(0xFF521A05),
    onSecondaryContainer = Color(0xFFFFDBD0),
    tertiary = TurboGreen,
    onTertiary = Color(0xFF00210E),
    tertiaryContainer = Color(0xFF003D1E),
    onTertiaryContainer = Color(0xFFA7FFCB),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = CarbonCard,
    surfaceContainerHigh = CarbonElevated,
    outline = CarbonBorder,
    outlineVariant = Color(0xFF1B263B),
    error = AlertRed,
    onError = Color.White
)

private val GameSpaceLightScheme = lightColorScheme(
    primary = LightCyan,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC2F3FF),
    onPrimaryContainer = Color(0xFF002630),
    secondary = LightOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDDD2),
    onSecondaryContainer = Color(0xFF3E0E00),
    tertiary = Color(0xFF008744),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFC2CFE0)
)

val GameSpaceShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GameSpaceTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GameSpaceDarkScheme else GameSpaceLightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GameSpaceTypography,
        shapes = GameSpaceShapes,
        content = content
    )
}
