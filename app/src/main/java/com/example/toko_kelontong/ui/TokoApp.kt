package com.example.toko_kelontong.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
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
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.notifikasi.PopUpNotifikasiHost
import com.example.toko_kelontong.ui.report.reportGraph
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun TokoApp(container: AppContainer) {
    val navController = rememberNavController()
    val initialSession by produceState<Session?>(initialValue = null) {
        value = container.sessionManager.session.first()
    }

    val start = initialSession ?: run {
        LoadingView()
        return
    }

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
                }
            }
    }

    MintaIzinJaringanLokal()

    val toast = remember { ToastState() }
    val scope = rememberCoroutineScope()

    CompositionLocalProvider(LocalToast provides toast) {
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
        }
    }
}
