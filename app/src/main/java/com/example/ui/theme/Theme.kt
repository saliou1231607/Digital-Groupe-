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

private val LightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = ElectricCyan,
    onSecondary = Color.White,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = OnCyanContainer,
    tertiary = WhatsAppGreen,
    onTertiary = Color.White,
    tertiaryContainer = WhatsAppContainer,
    onTertiaryContainer = OnWhatsAppContainer,
    background = IceBackground,
    onBackground = InkPrimary,
    surface = PureSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = InkSecondary,
    outline = BorderOutline,
    outlineVariant = BorderSubtle
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyCyan,
    onPrimary = DeepNavyDark,
    primaryContainer = DeepNavy,
    onPrimaryContainer = NavyContainer,
    secondary = ElectricCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF0A3D42),
    onSecondaryContainer = CyanContainer,
    tertiary = WhatsAppGreenBright,
    onTertiary = OnWhatsAppContainer,
    tertiaryContainer = Color(0xFF0E4429),
    onTertiaryContainer = WhatsAppContainer,
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1D3356)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DigitaleGroupeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
