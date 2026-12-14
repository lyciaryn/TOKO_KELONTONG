package com.example.toko_kelontong.ui.warung

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme

/**
 * Tanda merek Laris: kotak membulat gelap dengan ikon toko lime (di tema gelap kebalikannya).
 * Sudutnya sepertiga ukuran: 96dp -> 32dp, 48dp -> 16dp. Sama dengan res/drawable/ic_splash_tanda.xml.
 */
@Composable
fun TandaLaris(ukuran: Dp, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Box(
        modifier
            .size(ukuran)
            .background(colors.primary, RoundedCornerShape(ukuran / 3)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(LarisIcons.Store, contentDescription = null, tint = colors.primaryIcon, modifier = Modifier.size(ukuran / 2))
    }
}
