package com.example.toko_kelontong.ui.account

import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.model.Notifikasi
import com.example.toko_kelontong.ui.catalog.DataTab
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.common.formatQuantity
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
import com.example.toko_kelontong.ui.navigation.navigateToTab
import com.example.toko_kelontong.ui.navigation.tabScreen
import com.example.toko_kelontong.ui.notifikasi.NotifikasiScreen
import com.example.toko_kelontong.ui.notifikasi.NotifikasiViewModel
import com.example.toko_kelontong.ui.profil.GantiPasswordViewModel
import com.example.toko_kelontong.ui.profil.LembarEditProfil
import com.example.toko_kelontong.ui.profil.LembarUbahPassword
import com.example.toko_kelontong.ui.profil.ProfilViewModel
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.toko.JamOperasionalScreen
import com.example.toko_kelontong.ui.toko.JamOperasionalViewModel
import com.example.toko_kelontong.ui.toko.MetodePembayaranScreen
import com.example.toko_kelontong.ui.toko.MetodePembayaranViewModel
import com.example.toko_kelontong.ui.toko.ProfilTokoScreen
import com.example.toko_kelontong.ui.toko.ProfilTokoViewModel
import kotlinx.coroutines.launch

fun NavGraphBuilder.accountGraph(
    container: AppContainer,
    navController: NavHostController,
    session: () -> Session,
) {
    tabScreen(Routes.ACCOUNT, navController) {
        val scope = rememberCoroutineScope()
        val viewModel = appViewModel { AkunViewModel(container.ringkasanAkunRepository, container.tokoRepository) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        // Muat ulang setiap kali tab Akun dibuka, supaya status toko & jumlah notifikasi segar.
        LaunchedEffect(Unit) { viewModel.muat() }
        AccountScreen(
            session = session(),
            state = state,
            onOpenPengaturan = { navController.navigate(Routes.PENGATURAN) },
            onOpenNotifikasi = { navController.navigate(Routes.NOTIFIKASI) },
            onOpenProfilToko = { navController.navigate(Routes.PROFIL_TOKO) },
            onLogout = { scope.launch { container.authRepository.logout() } },
        )
    }

    detailScreen(Routes.PENGATURAN) {
        val pemilik = session().isPemilik
        val viewModel = appViewModel {
            PengaturanViewModel(
                container.authRepository, container.kasirRepository, container.tokoRepository, pemilik,
                container.productRepository, container.categoryRepository,
            )
        }
        val profilViewModel = appViewModel { ProfilViewModel(container.authRepository) }
        val passwordViewModel = appViewModel { GantiPasswordViewModel(container.authRepository) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val themeMode by container.themeManager.mode.collectAsStateWithLifecycle()
        val toast = LocalToast.current
        var lembar by rememberLembarPengaturan()
        // Dimuat ulang setiap kali layar ini tampil lagi, mis. setelah nama toko diubah di Profil toko.
        LaunchedEffect(Unit) { viewModel.muat() }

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
            onUbahAturan = { baru ->
                val lama = state.aturan
                viewModel.ubahAturan(baru)
                toast.tampilkan(
                    if (lama != null && baru.batasTransaksiBesar != lama.batasTransaksiBesar) {
                        "Batas transaksi besar: ${PilihanAturan.labelBatas(baru.batasTransaksiBesar)}"
                    } else {
                        "Stok minimum bawaan produk baru: ${formatQuantity(baru.stokMinimumDefault)}"
                    },
                    JenisToast.Info,
                )
            },
            onOpenProfilToko = { navController.navigate(Routes.PROFIL_TOKO) },
            onOpenJamOperasional = { navController.navigate(Routes.JAM_OPERASIONAL) },
            onOpenMetodePembayaran = { navController.navigate(Routes.METODE_PEMBAYARAN) },
            onOpenKelolaKasir = { navController.navigate(Routes.KELOLA_KASIR) },
            onOpenKategori = { navController.navigate(Routes.categories()) },
            onOpenSatuan = { navController.navigate(Routes.UNITS) },
            onOpenData = { tab -> navController.navigate(Routes.categories(tab.key)) },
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

    detailScreen(Routes.PROFIL_TOKO) {
        if (session().isPemilik) {
            val viewModel = appViewModel { ProfilTokoViewModel(container.tokoRepository) }
            ProfilTokoScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onOpenJamOperasional = { navController.navigate(Routes.JAM_OPERASIONAL) },
            )
        } else {
            AksesDitolak("Profil toko")
        }
    }

    detailScreen(Routes.JAM_OPERASIONAL) {
        if (session().isPemilik) {
            val viewModel = appViewModel { JamOperasionalViewModel(container.tokoRepository) }
            JamOperasionalScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        } else {
            AksesDitolak("Jam operasional")
        }
    }

    detailScreen(Routes.METODE_PEMBAYARAN) {
        if (session().isPemilik) {
            val viewModel = appViewModel { MetodePembayaranViewModel(container.tokoRepository) }
            MetodePembayaranScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        } else {
            AksesDitolak("Metode pembayaran")
        }
    }

    detailScreen(Routes.NOTIFIKASI) {
        val pemilik = session().isPemilik
        val viewModel = appViewModel { NotifikasiViewModel(container.notifikasiRepository) }
        NotifikasiScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            onBuka = { n -> navController.bukaNotifikasi(n, pemilik) },
            onPengaturan = { navController.navigate(Routes.PENGATURAN) },
        )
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
            AksesDitolak("Kelola Kasir")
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

/** Ditampilkan kalau kasir entah bagaimana membuka layar khusus pemilik. */
@Composable
private fun AksesDitolak(judul: String) {
    ScreenLayout(title = judul) {
        EmptyState(
            icon = LarisIcons.Lock,
            title = "Akses ditolak",
            message = "Halaman ini hanya untuk pemilik toko.",
        )
    }
}

/** Kunci untuk menitipkan pesan antar-layar lewat savedStateHandle. */
private const val PESAN_KASIR = "pesan_kasir"

/**
 * Buka layar yang berhubungan dengan notifikasi, seperti openNotif() di prototype. Dipakai layar
 * Notifikasi dan pop-up notifikasi. Pengaturan toko dan form produk khusus pemilik; untuk kasir
 * kebanyakan notifikasi cukup ditandai dibaca.
 */
internal fun NavHostController.bukaNotifikasi(n: Notifikasi, pemilik: Boolean) {
    when {
        n.tipe == "pembayaran" && pemilik -> navigate(Routes.METODE_PEMBAYARAN)
        n.tipe == "pembayaran" -> navigateToTab(Routes.CASHIER)
        (n.tipe == "keamanan" || n.tipe == "akun_kasir") && pemilik -> navigate(Routes.KELOLA_KASIR)
        n.tipe == "impor" && pemilik -> navigate(Routes.categories(DataTab.Impor.key))
        n.tipe == "perubahan_harga" && !pemilik -> navigateToTab(Routes.PRODUCTS)
        n.tipe == "jam_operasional" && pemilik -> navigate(Routes.JAM_OPERASIONAL)
        n.tipe == "tutup_kas" -> navigate(Routes.TUTUP_KAS)
        n.idProduk != null && pemilik -> navigate(Routes.productForm(n.idProduk))
        n.idTransaksi != null && pemilik -> navigate(Routes.detailTransaksi(n.idTransaksi))
        n.tipe == "transaksi_besar" && pemilik -> navigate(Routes.HISTORY) {
            popUpTo(Routes.HOME)
            launchSingleTop = true
        }
    }
}
