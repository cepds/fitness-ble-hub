package com.playtecnologia.fitnessblehub.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Body : AppDestination("body", "Corpo", Icons.Outlined.MonitorWeight)
    data object Training : AppDestination("training", "Treino", Icons.Outlined.FitnessCenter)
}

val topLevelDestinations = listOf(
    AppDestination.Body,
    AppDestination.Training,
)
