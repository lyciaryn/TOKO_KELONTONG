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
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.toko_kelontong.ui.components.LarisBottomBar
import com.example.toko_kelontong.ui.components.LocalScreenBottomInset
import com.example.toko_kelontong.ui.components.bottomBarInset
import com.example.toko_kelontong.ui.theme.LarisDimens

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
        Surface(Modifier.fillMaxSize()) {
            Box {
                CompositionLocalProvider(
                    LocalScreenBottomInset provides bottomBarInset(),
                    content = content,
                )
                LarisBottomBar(
                    items = MainTabs,
                    selectedRoute = route,
                    onSelect = { navController.navigateToTab(it.route) },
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
        Surface(Modifier.fillMaxSize()) {
            val systemBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            CompositionLocalProvider(
                LocalScreenBottomInset provides systemBar + LarisDimens.screenPadding,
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
