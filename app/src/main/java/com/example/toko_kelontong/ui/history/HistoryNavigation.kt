package com.example.toko_kelontong.ui.history

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.catalog.DataTab
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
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
            onOpen = { navController.navigate(Routes.detailTransaksi(it)) },
        )
    }

    // Dibuka dari Riwayat, Beranda kasir, layar sukses ("Lihat struk"), dan notifikasi transaksi besar.
    detailScreen(
        route = Routes.DETAIL_TRANSAKSI,
        arguments = listOf(navArgument("id") { type = NavType.IntType }),
    ) { entry ->
        val id = entry.arguments?.getInt("id") ?: 0
        DetailTransaksiScreen(
            viewModel = appViewModel { DetailTransaksiViewModel(container.transactionRepository, id) },
            onBack = { navController.popBackStack() },
        )
    }
}
