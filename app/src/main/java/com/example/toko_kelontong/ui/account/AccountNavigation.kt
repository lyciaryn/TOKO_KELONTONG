package com.example.toko_kelontong.ui.account

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.kasir.KelolaKasirScreen
import com.example.toko_kelontong.ui.kasir.KelolaKasirViewModel
import com.example.toko_kelontong.ui.kasir.TambahKasirScreen
import com.example.toko_kelontong.ui.kasir.TambahKasirViewModel
import androidx.compose.runtime.LaunchedEffect
import com.example.toko_kelontong.ui.profil.GantiPasswordScreen
import com.example.toko_kelontong.ui.profil.GantiPasswordViewModel
import com.example.toko_kelontong.ui.profil.ProfilScreen
import com.example.toko_kelontong.ui.profil.ProfilViewModel
import com.example.toko_kelontong.ui.navigation.tabScreen
import kotlinx.coroutines.launch

fun NavGraphBuilder.accountGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.ACCOUNT, navController) {
        val scope = rememberCoroutineScope()
        val themeMode by container.themeManager.mode.collectAsStateWithLifecycle()
        AccountScreen(
            session = session(),
            themeMode = themeMode,
            onThemeModeChange = container.themeManager::setMode,
            onOpenProfil = { navController.navigate(Routes.PROFIL) },
            onOpenGantiPassword = { navController.navigate(Routes.GANTI_PASSWORD) },
            onOpenKelolaKasir = { navController.navigate(Routes.KELOLA_KASIR) },
            onLogout = { scope.launch { container.authRepository.logout() } },
        )
    }
    detailScreen(Routes.PROFIL) {
        val viewModel = appViewModel { ProfilViewModel(container.authRepository) }
        ProfilScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
    }

    detailScreen(Routes.GANTI_PASSWORD) {
        val viewModel = appViewModel { GantiPasswordViewModel(container.authRepository) }
        GantiPasswordScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
    }

    detailScreen(Routes.KELOLA_KASIR) { entry ->
        if (session().isPemilik) {
            val viewModel = appViewModel { KelolaKasirViewModel(container.kasirRepository) }

            // Pesan titipan dari layar Tambah Kasir (lihat TAMBAH_KASIR di bawah).
            val pesan by entry.savedStateHandle.getStateFlow<String?>(PESAN_KASIR, null)
                .collectAsStateWithLifecycle()
            LaunchedEffect(pesan) {
                pesan?.let {
                    viewModel.muatUlang(it)
                    entry.savedStateHandle[PESAN_KASIR] = null
                }
            }

            KelolaKasirScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onTambah = { navController.navigate(Routes.TAMBAH_KASIR) },
            )
        } else {
            ScreenLayout(title = "Kelola Kasir") {
                EmptyState(
                    icon = Icons.Outlined.Lock,
                    title = "Akses ditolak",
                    message = "Halaman ini hanya untuk pemilik toko.",
                )
            }
        }
    }

    detailScreen(Routes.TAMBAH_KASIR) {
        if (session().isPemilik) {
            val viewModel = appViewModel { TambahKasirViewModel(container.kasirRepository) }
            TambahKasirScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onBerhasil = { nama ->
                    // Titipkan pesan ke layar sebelumnya (daftar kasir), lalu kembali ke sana.
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        PESAN_KASIR, "$nama berhasil ditambahkan sebagai kasir.",
                    )
                    navController.popBackStack()
                },
            )
        }
    }
}

/** Kunci untuk menitipkan pesan antar-layar lewat savedStateHandle. */
private const val PESAN_KASIR = "pesan_kasir"
