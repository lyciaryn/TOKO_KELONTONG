package com.example.toko_kelontong.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.kas.TutupKasScreen
import com.example.toko_kelontong.ui.kas.TutupKasViewModel
import com.example.toko_kelontong.ui.navigation.detailScreen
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
                viewModel = appViewModel { HomeViewModel(container.homeRepository::beranda) },
                onOpenTab = navController::navigateToTab,
                onAddProduct = { navController.navigate(Routes.productForm()) },
                onIsiStok = { navController.navigate(Routes.isiStok(it)) },
                onOpenData = { navController.navigate(Routes.categories(it.key)) },
                onOpenJamOperasional = { navController.navigate(Routes.JAM_OPERASIONAL) },
                onOpenTutupKas = { navController.navigate(Routes.TUTUP_KAS) },
                onOpenNotifikasi = { navController.navigate(Routes.NOTIFIKASI) },
                onOpenKelolaKasir = { navController.navigate(Routes.KELOLA_KASIR) },
            )
        } else {
            CashierHomeScreen(
                nama = current.nama,
                viewModel = appViewModel { HomeViewModel(container.homeRepository::beranda) },
                onOpenTab = navController::navigateToTab,
                onOpenTutupKas = { navController.navigate(Routes.TUTUP_KAS) },
                onOpenTransaksi = { navController.navigate(Routes.detailTransaksi(it)) },
                onOpenNotifikasi = { navController.navigate(Routes.NOTIFIKASI) },
            )
        }
    }

    // Pemilik dan kasir sama-sama bisa menutup kas; bedanya hanya di riwayat.
    detailScreen(Routes.TUTUP_KAS) {
        TutupKasScreen(
            viewModel = appViewModel { TutupKasViewModel(container.tutupKasRepository) },
            pemilik = session().isPemilik,
            onBack = { navController.popBackStack() },
        )
    }
}
