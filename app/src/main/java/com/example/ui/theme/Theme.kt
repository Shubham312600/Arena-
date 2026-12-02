package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArenaDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DeepOnPrimary,
    primaryContainer = CyanGlowContainer,
    onPrimaryContainer = OnCyanGlow,
    secondary = RoyalCobalt,
    onSecondary = SilverWhite,
    secondaryContainer = CobaltContainer,
    onSecondaryContainer = OnCobaltContainer,
    tertiary = MintAqua,
    onTertiary = DeepOnPrimary,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = OnMintContainer,
    background = MidnightCanvas,
    onBackground = SilverWhite,
    surface = DeepNavySurface,
    onSurface = SilverWhite,
    surfaceVariant = ElevatedNavyContainer,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ObsidianAbyss,
    surfaceContainerLow = MidnightCanvas,
    surfaceContainer = DeepNavySurface,
    surfaceContainerHigh = ElevatedNavyContainer,
    surfaceContainerHighest = HighNavyContainer,
    outline = HairlineCyanBorder,
    outlineVariant = DimSlate,
    error = CoralError,
    onError = DeepOnPrimary,
    errorContainer = CoralErrorContainer,
    onErrorContainer = OnCoralErrorContainer
)

private val ArenaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArenaAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArenaDarkColorScheme,
        typography = ArenaTypography,
        shapes = ArenaShapes,
        content = content
    )
}
