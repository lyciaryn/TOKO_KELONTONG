package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun Thumbnail(
    fallbackIcon: ImageVector,
    toneKey: Int,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    size: Dp = 52.dp,
    containerColor: Color? = null,
    /** Warna ikon cadangan; bawaan hitam (onAccent). */
    iconTint: Color? = null,
) {
    val tones = LarisTheme.colors.tones
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor ?: tones[toneKey.mod(tones.size)]),
        contentAlignment = Alignment.Center,
    ) {
        Icon(fallbackIcon, null, Modifier.size(size / 2), tint = iconTint ?: LarisTheme.colors.onAccent)
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
