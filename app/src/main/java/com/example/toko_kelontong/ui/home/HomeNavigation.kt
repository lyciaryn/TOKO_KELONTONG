package com.example.toko_kelontong.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.tabScreen
import com.example.toko_kelontong.ui.report.DashboardScreen
import com.example.toko_kelontong.ui.report.DashboardViewModel

fun NavGraphBuilder.homeGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.HOME, navController) {
        if (session().isPemilik) {
            DashboardScreen(
                session = session(),
                viewModel = appViewModel { DashboardViewModel(container.reportRepository) },
                onOpenReport = { navController.navigate(Routes.REPORTS) },
                onOpenImport = { navController.navigate(Routes.IMPORT) },
            )
        } else {
            HomeScreen(session())
        }
    }
}
