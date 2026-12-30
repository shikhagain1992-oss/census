package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private fun buildLightScheme(bgChoice: AppBackgroundChoice) = lightColorScheme(
    primary = CensusBluePrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = CensusBlueLight,
    onPrimaryContainer = CensusBluePrimary,
    secondary = CensusBlueHeader,
    onSecondary = SurfaceWhite,
    secondaryContainer = WarningBg,
    onSecondaryContainer = WarningText,
    background = bgChoice.color,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = bgChoice.color,
    onSurfaceVariant = TextSecondary,
    outline = BorderNeutral,
    outlineVariant = CensusBlueBorder,
    error = AlertRed,
    onError = SurfaceWhite,
    errorContainer = AlertRedBg,
    onErrorContainer = AlertRed
)

val CensusShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun CensusTrainingTheme(
    backgroundChoice: AppBackgroundChoice = AppBackgroundChoice.DEFAULT,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = buildLightScheme(backgroundChoice),
        typography = CensusTypography,
        shapes = CensusShapes,
        content = content
    )
}
