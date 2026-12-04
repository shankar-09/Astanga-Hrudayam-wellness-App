package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AyurvedicEditorialLightScheme = lightColorScheme(
    primary = DeepForestGreen,
    onPrimary = CrispWhite,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = WarmTurmericAmber,
    onSecondary = CrispWhite,
    secondaryContainer = TurmericAmberContainer,
    onSecondaryContainer = OnTurmericAmberContainer,
    tertiary = ForestGreenLight,
    onTertiary = CrispWhite,
    background = CrispWhite,
    onBackground = DarkCharcoal,
    surface = CrispWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftParchment,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = SoftParchment,
    surfaceContainer = SoftParchment,
    surfaceContainerHigh = ParchmentDeep,
    outline = ParchmentBorder,
    outlineVariant = ParchmentDeep,
    error = AvoidRed,
    onError = CrispWhite,
    errorContainer = AvoidRedContainer,
    onErrorContainer = AvoidRed
)

val AyurvedicShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AshtangaWellnessTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AyurvedicEditorialLightScheme,
        typography = Typography,
        shapes = AyurvedicShapes,
        content = content
    )
}
