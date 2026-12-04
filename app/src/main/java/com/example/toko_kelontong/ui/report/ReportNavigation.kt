package com.example.toko_kelontong.ui.report

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.ui.catalog.showProducts
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen

fun NavGraphBuilder.reportGraph(container: AppContainer, navController: NavHostController) {
    detailScreen(Routes.REPORTS) {
        ReportScreen(
            viewModel = appViewModel { ReportViewModel(container.reportRepository) },
            onBack = { navController.popBackStack() },
        )
    }
    detailScreen(Routes.IMPORT) {
        ImportScreen(
            viewModel = appViewModel {
                ImportViewModel(container.reportRepository, container.categoryRepository, container.unitRepository)
            },
            onShowProducts = { navController.showProducts(null, container) },
            onBack = { navController.popBackStack() },
        )
    }
}
