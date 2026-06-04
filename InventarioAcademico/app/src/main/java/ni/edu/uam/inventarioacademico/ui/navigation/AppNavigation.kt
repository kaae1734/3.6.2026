package ni.edu.uam.inventarioacademico.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ni.edu.uam.inventarioacademico.InventarioApplication
import ni.edu.uam.inventarioacademico.ui.screens.*
import ni.edu.uam.inventarioacademico.viewmodel.*

@Composable
fun AppNavigation(application: InventarioApplication) {
    val navController = rememberNavController()
    val repository = application.repository

    NavHost(
        navController = navController, 
        startDestination = AppScreens.Login.route,
        enterTransition = { fadeIn(animationSpec = tween(500)) + slideInHorizontally(animationSpec = tween(500)) },
        exitTransition = { fadeOut(animationSpec = tween(500)) + slideOutHorizontally(animationSpec = tween(500)) },
        popEnterTransition = { fadeIn(animationSpec = tween(500)) + slideInHorizontally(animationSpec = tween(500)) },
        popExitTransition = { fadeOut(animationSpec = tween(500)) + slideOutHorizontally(animationSpec = tween(500)) }
    ) {
        composable(AppScreens.Login.route) {
            LoginScreen(onLoginSuccess = {
                navController.navigate(AppScreens.Dashboard.route) {
                    popUpTo(AppScreens.Login.route) { inclusive = true }
                }
            })
        }

        composable(AppScreens.Dashboard.route) {
            val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModelFactory(repository))
            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToEquipos = { navController.navigate(AppScreens.EquipoList.route) },
                onNavigateToPrestamos = { navController.navigate(AppScreens.PrestamoList.route) },
                onNavigateToHistorial = { navController.navigate(AppScreens.Historial.route) }
            )
        }

        composable(AppScreens.EquipoList.route) {
            val equipoViewModel: EquipoViewModel = viewModel(factory = EquipoViewModelFactory(repository))
            EquipoListScreen(
                viewModel = equipoViewModel,
                onNavigateToForm = { id -> navController.navigate(AppScreens.EquipoForm.createRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppScreens.EquipoForm.route,
            arguments = listOf(navArgument("equipoId") { 
                type = NavType.StringType // Use String for nullable/optional
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val equipoIdStr = backStackEntry.arguments?.getString("equipoId")
            val equipoId = equipoIdStr?.toIntOrNull()
            val equipoViewModel: EquipoViewModel = viewModel(factory = EquipoViewModelFactory(repository))
            EquipoFormScreen(
                viewModel = equipoViewModel,
                equipoId = equipoId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppScreens.PrestamoList.route) {
            val prestamoViewModel: PrestamoViewModel = viewModel(factory = PrestamoViewModelFactory(repository))
            PrestamoListScreen(
                viewModel = prestamoViewModel,
                onNavigateToForm = { navController.navigate(AppScreens.PrestamoForm.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppScreens.PrestamoForm.route) {
            val prestamoViewModel: PrestamoViewModel = viewModel(factory = PrestamoViewModelFactory(repository))
            PrestamoFormScreen(
                viewModel = prestamoViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppScreens.Historial.route) {
            val prestamoViewModel: PrestamoViewModel = viewModel(factory = PrestamoViewModelFactory(repository))
            HistorialPrestamosScreen(
                viewModel = prestamoViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
