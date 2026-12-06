package com.example.toko_kelontong.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.navigateToTab
import com.example.toko_kelontong.ui.navigation.tabScreen

fun NavGraphBuilder.homeGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.HOME, navController) {
        val current = session()
        if (current.isPemilik) {
            OwnerHomeScreen(
                nama = current.nama,
                viewModel = appViewModel { HomeViewModel { container.homeRepository.ownerHome() } },
                onOpenTab = navController::navigateToTab,
                onAddProduct = { navController.navigate(Routes.productForm()) },
                onEditProduct = { navController.navigate(Routes.productForm(it)) },
                onOpenData = { navController.navigate(Routes.categories(it.key)) },
                onOpenJamOperasional = { navController.navigate(Routes.JAM_OPERASIONAL) },
            )
        } else {
            CashierHomeScreen(
                nama = current.nama,
                viewModel = appViewModel { HomeViewModel { container.homeRepository.cashierHome() } },
                onOpenTab = navController::navigateToTab,
            )
        }
    }
}
