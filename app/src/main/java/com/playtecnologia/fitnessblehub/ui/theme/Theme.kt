package com.playtecnologia.fitnessblehub.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColors = darkColorScheme(
    primary = FitGreen,
    secondary = FitBlue,
    tertiary = FitDanger,
    background = FitDark,
    surface = FitCard,
    surfaceVariant = FitCardAlt,
    onPrimary = FitDark,
    onSecondary = FitDark,
    onTertiary = FitDark,
    onBackground = FitWhite,
    onSurface = FitWhite,
    onSurfaceVariant = FitMuted,
)

@Composable
fun FitnessBleHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        content = content,
    )
}
