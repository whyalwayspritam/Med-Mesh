package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val MedMeshStandardColorScheme = darkColorScheme(
    primary = BioluminescentEmerald,
    onPrimary = ObsidianCanvas,
    primaryContainer = EmeraldDim,
    onPrimaryContainer = BioluminescentEmerald,
    secondary = ElectricCyan,
    onSecondary = ObsidianCanvas,
    secondaryContainer = CyanDim,
    onSecondaryContainer = ElectricCyan,
    tertiary = ClinicalAmber,
    onTertiary = ObsidianCanvas,
    error = CrimsonCoral,
    onError = TextPrimary,
    errorContainer = CrimsonDim,
    onErrorContainer = CrimsonCoral,
    background = ObsidianCanvas,
    onBackground = TextPrimary,
    surface = ElevatedSurface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceGlass,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    outlineVariant = BorderHighlight
)

private val MedMeshElderColorScheme = darkColorScheme(
    primary = ElderGold,
    onPrimary = ObsidianCanvas,
    primaryContainer = ElderGoldDim,
    onPrimaryContainer = ElderGold,
    secondary = BioluminescentEmerald,
    onSecondary = ObsidianCanvas,
    secondaryContainer = EmeraldDim,
    onSecondaryContainer = BioluminescentEmerald,
    tertiary = ElectricCyan,
    onTertiary = ObsidianCanvas,
    error = CrimsonCoral,
    onError = TextPrimary,
    errorContainer = CrimsonDim,
    onErrorContainer = CrimsonCoral,
    background = ObsidianCanvas,
    onBackground = TextPrimary,
    surface = ElevatedSurface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceGlass,
    onSurfaceVariant = TextPrimary,
    outline = ElderGold.copy(alpha = 0.45f),
    outlineVariant = SubtleBorder
)

val MedMeshShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MedMeshTheme(
    elderCareMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (elderCareMode) MedMeshElderColorScheme else MedMeshStandardColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MedMeshTypography,
        shapes = MedMeshShapes,
        content = content
    )
}
