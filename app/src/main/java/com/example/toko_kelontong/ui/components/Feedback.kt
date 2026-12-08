package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    /** Tombol opsional di bawah pesan, mis. "Tambah “durian”" di pencarian produk. */
    action: @Composable () -> Unit = {},
) {
    MessageState(
        icon = icon,
        iconContainer = LarisTheme.colors.mist,
        iconTint = LarisTheme.colors.onAccent,
        title = title,
        message = message,
        modifier = modifier,
        action = action,
    )
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageState(
        icon = LarisIcons.WifiOff,
        iconContainer = LarisTheme.colors.dangerSoft,
        iconTint = LarisTheme.colors.danger,
        title = "Gagal memuat data",
        message = message,
        modifier = modifier,
    ) {
        Button(onClick = onRetry, shape = MaterialTheme.shapes.small) { Text("Coba lagi") }
    }
}

@Composable
private fun MessageState(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(iconContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, Modifier.size(38.dp), tint = iconTint)
        }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            message,
            modifier = Modifier.widthIn(max = 280.dp),
            color = LarisTheme.colors.ink2,
            textAlign = TextAlign.Center,
        )
        action()
    }
}
