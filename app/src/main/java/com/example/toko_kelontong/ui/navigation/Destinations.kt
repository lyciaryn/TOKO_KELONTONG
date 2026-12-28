package com.example.toko_kelontong.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.toko_kelontong.ui.components.KecilkanSaatGulir
import com.example.toko_kelontong.ui.components.FavrBottomBar
import androidx.compose.runtime.remember
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.example.toko_kelontong.ui.components.LocalScreenBottomInset
import com.example.toko_kelontong.ui.components.bottomBarInset
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.latarBercahaya

fun NavGraphBuilder.tabScreen(
    route: String,
    navController: NavHostController,
    content: @Composable () -> Unit,
) {
    composable(
        route = route,
        exitTransition = { if (targetState.isDetail) pushExit() else ExitTransition.None },
        popEnterTransition = { if (initialState.isDetail) popEnter() else EnterTransition.None },
    ) {
        Surface(Modifier.fillMaxSize().latarBercahaya(), color = Color.Transparent) {
            // Bar mengecil saat isi layar digulir ke bawah.
            val gulir = remember { KecilkanSaatGulir() }
            Box(Modifier.nestedScroll(gulir)) {
                CompositionLocalProvider(
                    LocalScreenBottomInset provides bottomBarInset(),
                    content = content,
                )
                FavrBottomBar(
                    items = MainTabs,
                    selectedRoute = route,
                    onSelect = { if (it.route != route) navController.navigateToTab(it.route) },
                    kecil = gulir.kecil,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

fun NavGraphBuilder.detailScreen(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable(
        route = route,
        arguments = arguments,
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { popEnter() },
        popExitTransition = { popExit() },
    ) { entry ->
        Surface(Modifier.fillMaxSize().latarBercahaya(), color = Color.Transparent) {
            val systemBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            CompositionLocalProvider(
                LocalScreenBottomInset provides systemBar + FavrDimens.screenPadding,
            ) {
                content(entry)
            }
        }
    }
}

private val NavBackStackEntry.isDetail: Boolean
    get() = destination.route.let { route ->
        route !in Routes.Auth && MainTabs.none { it.route == route }
    }
