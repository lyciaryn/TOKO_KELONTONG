package com.example.toko_kelontong.ui.history

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.tabScreen

fun NavGraphBuilder.historyGraph(navController: NavHostController) {
    tabScreen(Routes.HISTORY, navController) {
        HistoryScreen()
    }
}
