package com.example.toko_kelontong.ui.history

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.catalog.DataTab
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.tabScreen

fun NavGraphBuilder.historyGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.HISTORY, navController) {
        HistoryScreen(
            viewModel = appViewModel { HistoryViewModel(container.transactionRepository) },
            isPemilik = session().isPemilik,
            onExport = { navController.navigate(Routes.categories(DataTab.Ekspor.key)) },
        )
    }
}
