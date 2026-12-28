package com.example.toko_kelontong.ui

import com.example.toko_kelontong.ui.cashier.cashierViewModel
import com.example.toko_kelontong.ui.components.LocalJumlahKeranjang
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.account.accountGraph
import com.example.toko_kelontong.ui.account.bukaNotifikasi
import com.example.toko_kelontong.ui.auth.authGraph
import com.example.toko_kelontong.ui.cashier.cashierGraph
import com.example.toko_kelontong.ui.catalog.catalogGraph
import com.example.toko_kelontong.ui.common.MintaIzinJaringanLokal
import com.example.toko_kelontong.ui.components.LoadingView
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.ToastHost
import com.example.toko_kelontong.ui.components.ToastState
import com.example.toko_kelontong.ui.history.historyGraph
import com.example.toko_kelontong.ui.home.homeGraph
import com.example.toko_kelontong.ui.navigation.MainTabs
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.notifikasi.PopUpNotifikasiHost
import com.example.toko_kelontong.ui.report.reportGraph
import com.example.toko_kelontong.ui.splash.FavrSplash
import com.example.toko_kelontong.ui.splash.LocalLogoLogin
import com.example.toko_kelontong.ui.splash.LogoLogin
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * [onSesiTerbaca] dipanggil sekali setelah sesi tersimpan terbaca (splash sistem boleh hilang).
 * [onTendaTerlihat] memberi tahu apakah tenda warung sedang terlihat (ikon status bar dibuat gelap).
 * [splashSistemHilang] true setelah splash sistem hilang; animasi splash baru dimulai sesudahnya.
 */
@Composable
fun TokoApp(
    container: AppContainer,
    onSesiTerbaca: () -> Unit = {},
    onTendaTerlihat: (Boolean) -> Unit = {},
    splashSistemHilang: () -> Boolean = { true },
) {
    val navController = rememberNavController()
    val initialSession by produceState<Session?>(initialValue = null) {
        value = container.sessionManager.session.first()
    }

    val start = initialSession ?: run {
        LoadingView()
        return
    }
    LaunchedEffect(Unit) { onSesiTerbaca() }

    // Splash animasi tampil sekali setiap aplikasi dibuka (tidak diulang saat layar diputar).
    var splashSelesai by rememberSaveable { mutableStateOf(false) }
    val logoLogin = remember { LogoLogin(sembunyi = !splashSelesai) }
    val rute = navController.currentBackStackEntryAsState().value?.destination?.route
    val tendaTerlihat = !splashSelesai || rute in Routes.Auth
    SideEffect { onTendaTerlihat(tendaTerlihat) }

    val session by container.sessionManager.session
        .collectAsStateWithLifecycle(initialValue = start)

    LaunchedEffect(navController) {
        container.sessionManager.session
            .map { it.isLoggedIn }
            .distinctUntilChanged()
            .collect { loggedIn ->
                val route = navController.currentDestination?.route
                if (!loggedIn && route != null && route !in Routes.Auth) {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) }
                    // Buang state tab yang tersimpan supaya akun berikutnya tidak melihat data akun sebelumnya.
                    MainTabs.forEach { navController.clearBackStack(it.route) }
                }
            }
    }

    MintaIzinJaringanLokal()

    val toast = remember { ToastState() }
    val scope = rememberCoroutineScope()

    // Lencana jumlah keranjang di tab Kasir (keranjang dipegang CashierViewModel milik Activity).
    val jumlahKeranjang = if (session.isLoggedIn) {
        cashierViewModel(container).state.collectAsStateWithLifecycle().value.cart.jumlahItem
    } else 0.0

    CompositionLocalProvider(
        LocalToast provides toast,
        LocalLogoLogin provides logoLogin,
        LocalJumlahKeranjang provides jumlahKeranjang,
    ) {
        Box(Modifier.fillMaxSize()) {
            Surface(Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = if (start.isLoggedIn) Routes.HOME else Routes.LOGIN,
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { ExitTransition.None },
                ) {
                    authGraph(container, navController)
                    homeGraph(container, navController) { session }
                    reportGraph(container, navController)
                    catalogGraph(container, navController) { session }
                    cashierGraph(container, navController)
                    historyGraph(container, navController) { session }
                    accountGraph(container, navController) { session }
                }
            }
            // Notifikasi baru dari server muncul sebentar di atas layar (selama sudah masuk).
            PopUpNotifikasiHost(
                repository = container.notifikasiRepository,
                akun = session.email.takeIf { session.isLoggedIn },
                onBuka = { n ->
                    scope.launch { container.notifikasiRepository.baca(n.idNotifikasi) }
                    navController.bukaNotifikasi(n, session.isPemilik)
                },
            )
            // Pesan singkat melayang di atas semua layar.
            ToastHost(toast)

            if (!splashSelesai) {
                FavrSplash(
                    tujuanLogo = logoLogin.posisi,
                    splashSistemHilang = splashSistemHilang,
                    onSelesai = {
                        splashSelesai = true
                        logoLogin.sembunyi = false
                    },
                )
            }
        }
    }
}
