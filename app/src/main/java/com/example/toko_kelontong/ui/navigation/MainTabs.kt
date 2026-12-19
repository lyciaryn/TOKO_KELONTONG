package com.example.toko_kelontong.ui.navigation

import androidx.compose.material.icons.outlined.Home
import androidx.navigation.NavHostController
import com.example.toko_kelontong.ui.components.BottomBarItem
import com.example.toko_kelontong.ui.components.GayaIkon
import com.example.toko_kelontong.ui.theme.LarisIcons

val MainTabs = listOf(
    BottomBarItem(Routes.HOME, "Beranda", LarisIcons.Home),
    BottomBarItem(Routes.PRODUCTS, "Produk", LarisIcons.Box, gaya = GayaIkon.Goyang),
    BottomBarItem(Routes.CASHIER, "Kasir", LarisIcons.Scan, isPrimary = true, gaya = GayaIkon.Putar),
    BottomBarItem(Routes.HISTORY, "Riwayat", LarisIcons.Receipt, gaya = GayaIkon.Cetak),
    BottomBarItem(Routes.ACCOUNT, "Akun", LarisIcons.User, gaya = GayaIkon.Angguk),
)

fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
