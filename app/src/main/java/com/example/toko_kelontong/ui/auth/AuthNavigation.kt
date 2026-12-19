package com.example.toko_kelontong.ui.auth

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.ThemeMode
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.ui.common.appViewModel
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.ToastState
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.theme.LocalDarkTheme

fun NavGraphBuilder.authGraph(container: AppContainer, navController: NavHostController) {
    val openHome = { navController.navigate(Routes.HOME) { popUpTo(0) } }

    composable(Routes.LOGIN) {
        val viewModel = appViewModel { AuthViewModel(container.authRepository) }
        val session by container.sessionManager.session.collectAsStateWithLifecycle(initialValue = null)
        val gelap = LocalDarkTheme.current
        val toast = LocalToast.current
        LoginScreen(
            viewModel = viewModel,
            alasanKeluar = session?.alasanKeluar,
            pesanKeluar = session?.pesanKeluar,
            onSuccess = { pengguna ->
                toast.sapa(pengguna)
                openHome()
            },
            onGoToRegister = { navController.navigate(Routes.REGISTER) },
            onGantiTema = {
                container.themeManager.setMode(if (gelap) ThemeMode.Light else ThemeMode.Dark)
            },
        )
    }
    composable(Routes.REGISTER) {
        val viewModel = appViewModel { AuthViewModel(container.authRepository) }
        val toast = LocalToast.current
        val gelap = LocalDarkTheme.current
        RegisterScreen(
            viewModel = viewModel,
            onSuccess = { pengguna ->
                toast.sapa(pengguna)
                openHome()
            },
            onBackToLogin = { navController.popBackStack() },
            onGantiTema = {
                container.themeManager.setMode(if (gelap) ThemeMode.Light else ThemeMode.Dark)
            },
        )
    }
}

/** "Halo, Fathin! Anda masuk sebagai Pemilik." setelah login/daftar berhasil. */
private fun ToastState.sapa(pengguna: Pengguna?) {
    if (pengguna == null) return
    val namaDepan = pengguna.nama.trim().substringBefore(' ')
    val peran = pengguna.peran.replaceFirstChar { it.uppercase() }
    tampilkan("Halo, $namaDepan! Anda masuk sebagai $peran.")
}
