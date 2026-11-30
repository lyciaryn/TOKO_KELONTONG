package com.example.toko_kelontong.ui.account

import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.AppContainer
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.navigation.Routes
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
            onLogout = { scope.launch { container.authRepository.logout() } },
        )
    }
}
