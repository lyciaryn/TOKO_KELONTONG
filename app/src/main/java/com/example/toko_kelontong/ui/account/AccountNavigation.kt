package com.example.toko_kelontong.ui.account

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.JenisToast
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.kasir.KelolaKasirScreen
import com.example.toko_kelontong.ui.kasir.KelolaKasirViewModel
import com.example.toko_kelontong.ui.kasir.TambahKasirScreen
import com.example.toko_kelontong.ui.kasir.TambahKasirViewModel
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.detailScreen
import com.example.toko_kelontong.ui.navigation.tabScreen
import com.example.toko_kelontong.ui.profil.GantiPasswordViewModel
import com.example.toko_kelontong.ui.profil.LembarEditProfil
import com.example.toko_kelontong.ui.profil.LembarUbahPassword
import com.example.toko_kelontong.ui.profil.ProfilViewModel
import kotlinx.coroutines.launch

fun NavGraphBuilder.accountGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.ACCOUNT, navController) {
        val scope = rememberCoroutineScope()
        val viewModel = appViewModel { AkunViewModel(container.ringkasanAkunRepository) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        // Muat ulang setiap kali tab Akun dibuka, supaya status toko & jumlah notifikasi segar.
        LaunchedEffect(Unit) { viewModel.muat() }
        AccountScreen(
            session = session(),
            state = state,
            onOpenPengaturan = { navController.navigate(Routes.PENGATURAN) },
            onOpenNotifikasi = { navController.navigate(Routes.segeraHadir("Notifikasi")) },
            onOpenProfilToko = { navController.navigate(Routes.segeraHadir("Profil toko")) },
            onLogout = { scope.launch { container.authRepository.logout() } },
        )
    }

    detailScreen(Routes.PENGATURAN) {
        val pemilik = session().isPemilik
        val viewModel = appViewModel { PengaturanViewModel(container.authRepository, container.kasirRepository, pemilik) }
        val profilViewModel = appViewModel { ProfilViewModel(container.authRepository) }
        val passwordViewModel = appViewModel { GantiPasswordViewModel(container.authRepository) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val themeMode by container.themeManager.mode.collectAsStateWithLifecycle()
        val toast = LocalToast.current
        var lembar by rememberLembarPengaturan()

        LaunchedEffect(state.pesanError) {
            state.pesanError?.let {
                toast.tampilkan(it, JenisToast.Error)
                viewModel.pesanErrorDitampilkan()
            }
        }

        PengaturanScreen(
            session = session(),
            state = state,
            themeMode = themeMode,
            onThemeModeChange = container.themeManager::setMode,
            onBack = { navController.popBackStack() },
            onBukaLembar = { lembar = it },
            onUbahNotifikasi = { kunci, nyala ->
                viewModel.ubahPreferensi(kunci, nyala)
                toast.tampilkan(if (nyala) "Alert diaktifkan" else "Alert dimatikan untuk akun Anda", JenisToast.Info)
            },
            onOpenKelolaKasir = { navController.navigate(Routes.KELOLA_KASIR) },
            onOpenKategori = { navController.navigate(Routes.categories()) },
            onOpenSatuan = { navController.navigate(Routes.UNITS) },
            onSegeraHadir = { judul -> navController.navigate(Routes.segeraHadir(judul)) },
        )

        val tutup = { lembar = null }
        val berhasil = { pesan: String ->
            lembar = null
            toast.tampilkan(pesan)
            viewModel.muat() // nomor HP di baris "Edit profil" ikut diperbarui
        }
        when (lembar) {
            LembarPengaturan.EditProfil -> LembarEditProfil(profilViewModel, tutup, berhasil)
            LembarPengaturan.UbahPassword -> LembarUbahPassword(passwordViewModel, tutup, berhasil)
            LembarPengaturan.Tentang -> LembarTentang(tutup)
            null -> Unit
        }
    }

    // Layar sementara untuk menu yang API-nya belum ada (profil toko, jam buka, pembayaran, notifikasi).
    detailScreen(
        route = Routes.SEGERA_HADIR,
        arguments = listOf(navArgument("judul") { type = NavType.StringType }),
    ) { entry ->
        val judul = entry.arguments?.getString("judul").orEmpty()
        ScreenLayout(title = judul, onBack = { navController.popBackStack() }) {
            EmptyState(
                icon = Icons.Outlined.HourglassEmpty,
                title = "Segera hadir",
                message = "Fitur $judul sedang disiapkan.",
            )
        }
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
                        PESAN_KASIR, "Akun ${nama.trim().substringBefore(' ')} dibuat. Kasir bisa langsung masuk.",
                    )
                    navController.popBackStack()
                },
            )
        }
    }
}

/** Kunci untuk menitipkan pesan antar-layar lewat savedStateHandle. */
private const val PESAN_KASIR = "pesan_kasir"
