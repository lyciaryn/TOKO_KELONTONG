package com.example.toko_kelontong.ui.auth

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.theme.AuthTheme

fun NavGraphBuilder.authGraph(container: AppContainer, navController: NavHostController) {
    val openHome = { navController.navigate(Routes.HOME) { popUpTo(0) } }

    composable(Routes.LOGIN) {
        val viewModel = appViewModel { AuthViewModel(container.authRepository) }
        AuthTheme {
            LoginScreen(
                viewModel = viewModel,
                onSuccess = openHome,
                onGoToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }
    }
    composable(Routes.REGISTER) {
        val viewModel = appViewModel { AuthViewModel(container.authRepository) }
        AuthTheme {
            RegisterScreen(
                viewModel = viewModel,
                onSuccess = openHome,
                onBackToLogin = { navController.popBackStack() },
            )
        }
    }
}
