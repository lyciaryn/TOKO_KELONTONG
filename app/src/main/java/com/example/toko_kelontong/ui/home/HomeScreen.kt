package com.example.toko_kelontong.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.runtime.Composable
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ScreenLayout

@Composable
fun HomeScreen(session: Session) {
    ScreenLayout(
        title = "Halo, ${session.nama.orEmpty()}",
        subtitle = "Peran: ${session.peran.orEmpty()}",
    ) {
        EmptyState(
            icon = Icons.Outlined.Dashboard,
            title = "Dashboard belum tersedia",
            message = "Ringkasan penjualan akan tampil di sini.",
        )
    }
}
