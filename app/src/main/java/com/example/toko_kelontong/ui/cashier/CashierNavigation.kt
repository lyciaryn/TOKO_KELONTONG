package com.example.toko_kelontong.ui.cashier

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.navigation.tabScreen

fun NavGraphBuilder.cashierGraph(navController: NavHostController) {
    tabScreen(Routes.CASHIER, navController) {
        CashierScreen()
    }
}
