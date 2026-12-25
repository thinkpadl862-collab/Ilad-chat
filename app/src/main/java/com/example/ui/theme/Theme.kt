package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DardaDarkColorScheme = darkColorScheme(
    primary = DardaCrimson,
    onPrimary = Color.White,
    primaryContainer = DardaCrimsonContainer,
    onPrimaryContainer = Color(0xFFFFD8DC),
    secondary = CrispWhite,
    onSecondary = ObsidianBg,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = CrispWhite,
    tertiary = PremiumGold,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = ObsidianSurface,
    onSurface = CrispWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianHighest,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF22222B),
    error = DardaCrimsonBright,
    onError = Color.White
)

private val DardaLightColorScheme = lightColorScheme(
    primary = DardaCrimson,
    onPrimary = Color.White,
    primaryContainer = DardaCrimsonContainerLight,
    onPrimaryContainer = DardaCrimsonDark,
    secondary = LightText,
    onSecondary = Color.White,
    secondaryContainer = LightElevated,
    onSecondaryContainer = LightText,
    tertiary = WarningAmber,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightElevated,
    onSurfaceVariant = LightMuted,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F3F7),
    surfaceContainer = LightElevated,
    surfaceContainerHigh = Color(0xFFE4E4EC),
    outline = LightBorder,
    outlineVariant = Color(0xFFE6E6EE),
    error = DardaCrimson,
    onError = Color.White
)

private val DardaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DardaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DardaDarkColorScheme else DardaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DardaShapes,
        content = content
    )
}
