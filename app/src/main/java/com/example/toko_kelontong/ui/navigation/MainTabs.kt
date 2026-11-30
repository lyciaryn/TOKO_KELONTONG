package com.example.toko_kelontong.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.navigation.NavHostController
import com.example.toko_kelontong.ui.components.BottomBarItem

val MainTabs = listOf(
    BottomBarItem(Routes.HOME, "Beranda", Icons.Outlined.Home),
    BottomBarItem(Routes.PRODUCTS, "Produk", Icons.Outlined.Inventory2),
    BottomBarItem(Routes.CASHIER, "Kasir", Icons.Outlined.QrCodeScanner, isPrimary = true),
    BottomBarItem(Routes.HISTORY, "Riwayat", Icons.AutoMirrored.Outlined.ReceiptLong),
    BottomBarItem(Routes.ACCOUNT, "Akun", Icons.Outlined.Person),
)

fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
