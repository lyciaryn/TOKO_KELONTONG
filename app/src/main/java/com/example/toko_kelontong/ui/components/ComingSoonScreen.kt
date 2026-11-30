package com.example.toko_kelontong.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun ComingSoonScreen(title: String, icon: ImageVector) {
    ScreenLayout(title = title) {
        EmptyState(icon = icon, title = "Belum tersedia", message = "Fitur $title sedang disiapkan.")
    }
}
