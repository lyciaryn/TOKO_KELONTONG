package com.example.toko_kelontong.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.kas.TutupKasScreen
import com.example.toko_kelontong.ui.kas.TutupKasViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
import com.example.toko_kelontong.ui.navigation.navigateToTab
import com.example.toko_kelontong.ui.navigation.tabScreen
import com.example.toko_kelontong.ui.stok.LembarIsiStokProduk

fun NavGraphBuilder.homeGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.HOME, navController) {
        val current = session()
        if (current.isPemilik) {
            val berandaVm = appViewModel { HomeViewModel(container.homeRepository::beranda) }
            var isiStok by rememberSaveable { mutableStateOf<Int?>(null) }
            var sesiIsiStok by rememberSaveable { mutableIntStateOf(0) }
            OwnerHomeScreen(
                nama = current.nama,
                viewModel = berandaVm,
                onOpenTab = navController::navigateToTab,
                onAddProduct = { navController.navigate(Routes.productForm()) },
                onIsiStok = {
                    sesiIsiStok++
                    isiStok = it
                },
                onOpenData = { navController.navigate(Routes.categories(it.key)) },
                onOpenJamOperasional = { navController.navigate(Routes.JAM_OPERASIONAL) },
                onOpenTutupKas = { navController.navigate(Routes.TUTUP_KAS) },
                onOpenNotifikasi = { navController.navigate(Routes.NOTIFIKASI) },
                onOpenKelolaKasir = { navController.navigate(Routes.KELOLA_KASIR) },
            )
            // Isi stok dari kartu "Stok menipis" tampil sebagai lembar bawah; setelah tersimpan Beranda dimuat ulang.
            isiStok?.let { id ->
                LembarIsiStokProduk(
                    container, id, sesiIsiStok,
                    onTutup = { isiStok = null },
                    onSelesai = {
                        isiStok = null
                        berandaVm.load()
                    },
                )
            }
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
