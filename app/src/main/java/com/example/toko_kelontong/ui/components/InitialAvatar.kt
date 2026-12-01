package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme

/** "Dimas Prasetyo" -> "DP", "Budi" -> "B". */
fun inisialNama(nama: String): String =
    nama.trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

/** Kotak membulat berisi inisial nama. Warnanya diambil dari palet `tones` milik tema. */
@Composable
fun InitialAvatar(
    nama: String,
    toneKey: Int,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
) {
    val tones = LarisTheme.colors.tones
    Surface(
        modifier = modifier.size(size),
        shape = if (size >= 64.dp) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.medium,
        color = tones[Math.floorMod(toneKey, tones.size)],
        contentColor = LarisTheme.colors.onAccent,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                inisialNama(nama),
                style = if (size >= 64.dp) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.labelLarge,
            )
        }
    }
}
