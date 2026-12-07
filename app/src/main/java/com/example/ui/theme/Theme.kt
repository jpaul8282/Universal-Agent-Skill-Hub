package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SupersonicDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnElectricCyan,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = SupersonicMint,
    onSecondary = OnElectricCyan,
    secondaryContainer = DeepMintContainer,
    onSecondaryContainer = SupersonicMint,
    tertiary = SolarAmber,
    onTertiary = ObsidianVoid,
    tertiaryContainer = DeepAmberContainer,
    onTertiaryContainer = SolarAmber,
    error = CrimsonCoral,
    onError = ObsidianVoid,
    errorContainer = DeepCrimsonContainer,
    onErrorContainer = CrimsonCoral,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = SlateBorderSubtle
)

val SupersonicShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SupersonicBotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SupersonicDarkColorScheme,
        typography = SupersonicTypography,
        shapes = SupersonicShapes,
        content = content
    )
}
