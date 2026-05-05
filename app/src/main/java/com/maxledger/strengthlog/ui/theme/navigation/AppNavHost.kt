package com.maxledger.strengthlog.ui.theme.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.maxledger.strengthlog.ui.theme.screen.ExerciseScreen
import com.maxledger.strengthlog.ui.theme.screen.HomeScreen
import com.maxledger.strengthlog.ui.theme.screen.SettingsScreen
import com.maxledger.strengthlog.ui.theme.screen.SplashScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Route.Splash
    ) {
        composable<Route.Splash> {
            SplashScreen(
                onFinish = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Splash) { inclusive = true }
                    }
                }
            )
        }

        composable<Route.Home> {
            HomeScreen(
                onExerciseClick = { type ->
                    navController.navigate(Route.Exercise(type))
                },
                onSettingsClick = {
                    navController.navigate(Route.Settings)
                }
            )
        }

        composable<Route.Exercise> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Exercise>()
            ExerciseScreen(
                type = route.type,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<Route.Settings> {
            SettingsScreen(onBackClick = { navController.popBackStack() })
        }
    }
}