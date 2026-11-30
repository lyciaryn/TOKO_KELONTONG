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

    detailScreen(Routes.KELOLA_KASIR) {
        if (session().isPemilik) {
            val viewModel = appViewModel { KelolaKasirViewModel(container.kasirRepository) }
            KelolaKasirScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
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
}
