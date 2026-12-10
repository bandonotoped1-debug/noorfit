package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NoorFitDarkColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = ObsidianVoid,
    primaryContainer = DeepBronzeGold.copy(alpha = 0.28f),
    onPrimaryContainer = LuminousGold,
    secondary = EmeraldNoor,
    onSecondary = ObsidianVoid,
    secondaryContainer = EmeraldNoor.copy(alpha = 0.16f),
    onSecondaryContainer = EmeraldNoor,
    tertiary = SapphireHydration,
    onTertiary = ObsidianVoid,
    tertiaryContainer = SapphireHydration.copy(alpha = 0.18f),
    onTertiaryContainer = SapphireHydration,
    background = ObsidianVoid,
    onBackground = PearlText,
    surface = ObsidianSurface,
    onSurface = PearlText,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = MutedSilver,
    outline = ObsidianBorder,
    outlineVariant = DeepBronzeGold.copy(alpha = 0.4f),
    error = CrimsonError,
    onError = PearlText
)

val NoorFitShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoorFitTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NoorFitDarkColorScheme,
        typography = NoorFitTypography,
        shapes = NoorFitShapes,
        content = content
    )
}
