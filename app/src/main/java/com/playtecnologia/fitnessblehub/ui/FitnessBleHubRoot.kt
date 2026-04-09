package com.playtecnologia.fitnessblehub.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.playtecnologia.fitnessblehub.ui.navigation.AppDestination
import com.playtecnologia.fitnessblehub.ui.navigation.topLevelDestinations
import com.playtecnologia.fitnessblehub.ui.screen.body.BodyScreen
import com.playtecnologia.fitnessblehub.ui.screen.onboarding.OnboardingScreen
import com.playtecnologia.fitnessblehub.ui.screen.training.TrainingScreen
import com.playtecnologia.fitnessblehub.ui.theme.FitCard
import com.playtecnologia.fitnessblehub.ui.theme.FitDark
import com.playtecnologia.fitnessblehub.ui.theme.FitGreen
import com.playtecnologia.fitnessblehub.ui.theme.FitWhite
import com.playtecnologia.fitnessblehub.ui.viewmodel.RootViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessBleHubRoot() {
    val rootViewModel: RootViewModel = hiltViewModel()
    val requiresOnboarding = rootViewModel.requiresOnboarding.collectAsStateWithLifecycle().value

    if (requiresOnboarding) {
        OnboardingScreen(viewModel = hiltViewModel())
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = navBackStackEntry?.destination?.route
    val currentDestination = topLevelDestinations.firstOrNull { it.route == currentRoute } ?: AppDestination.Body

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = "FitSync | ${currentDestination.label}")
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = FitDark,
                    titleContentColor = FitWhite,
                ),
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = FitCard,
            ) {
                topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FitDark,
                            selectedTextColor = FitGreen,
                            indicatorColor = FitGreen,
                            unselectedIconColor = FitWhite,
                            unselectedTextColor = FitWhite,
                        ),
                    )
                }
            }
        },
        containerColor = FitDark,
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Body.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AppDestination.Body.route) {
                BodyScreen(viewModel = hiltViewModel())
            }
            composable(AppDestination.Training.route) {
                TrainingScreen(viewModel = hiltViewModel())
            }
        }
    }
}
