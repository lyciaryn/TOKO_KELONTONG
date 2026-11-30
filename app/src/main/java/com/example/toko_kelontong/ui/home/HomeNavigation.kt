package com.example.toko_kelontong.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.tabScreen

fun NavGraphBuilder.homeGraph(navController: NavHostController, session: () -> Session) {
    tabScreen(Routes.HOME, navController) {
        HomeScreen(session())
    }
}
