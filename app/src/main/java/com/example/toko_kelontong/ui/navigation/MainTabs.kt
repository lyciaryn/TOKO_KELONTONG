package com.example.toko_kelontong.ui.navigation

import androidx.compose.material.icons.outlined.Home
import androidx.navigation.NavHostController
import com.example.toko_kelontong.ui.components.BottomBarItem
import com.example.toko_kelontong.ui.theme.LarisIcons

val MainTabs = listOf(
    BottomBarItem(Routes.HOME, "Beranda", LarisIcons.Home),
    BottomBarItem(Routes.PRODUCTS, "Produk", LarisIcons.Box),
    BottomBarItem(Routes.CASHIER, "Kasir", LarisIcons.Scan, isPrimary = true),
    BottomBarItem(Routes.HISTORY, "Riwayat", LarisIcons.Receipt),
    BottomBarItem(Routes.ACCOUNT, "Akun", LarisIcons.User),
)

fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
