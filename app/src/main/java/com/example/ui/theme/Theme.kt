package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MobiWorldDarkColorScheme = darkColorScheme(
    primary = IceCyan,
    onPrimary = ObsidianBg,
    primaryContainer = SoftCyanContainer,
    onPrimaryContainer = IceCyan,
    secondary = ElectricCobalt,
    onSecondary = Color.White,
    secondaryContainer = ElevatedSlate,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = EmeraldVerified,
    onTertiary = ObsidianBg,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldVerified,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = DeepNavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = DeepNavySurface,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = HighestSlate,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1D2940),
    error = CoralError,
    onError = ObsidianBg,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

private val MobiWorldLightColorScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = ElectricCobalt,
    onSecondary = Color.White,
    secondaryContainer = DaylightElevated,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = EmeraldVerified,
    onTertiary = Color.White,
    background = DaylightBg,
    onBackground = TextPrimaryLight,
    surface = DaylightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = DaylightElevated,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    error = Color(0xFFE11D48),
    onError = Color.White
)

val MobiWorldShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MobiWorldTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MobiWorldDarkColorScheme else MobiWorldLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MobiWorldTypography,
        shapes = MobiWorldShapes,
        content = content
    )
}
