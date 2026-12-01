package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.LocalDarkTheme

/** Kotak keterangan berwarna kabut (mist) dengan ikon info, seperti di prototype. */
@Composable
fun InfoBox(text: String, modifier: Modifier = Modifier) = InfoBox(AnnotatedString(text), modifier)

@Composable
fun InfoBox(text: AnnotatedString, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        // Di tema gelap, warna kabut terlalu terang, jadi pakai warna "track" yang gelap.
        color = if (LocalDarkTheme.current) colors.track else colors.mist,
        contentColor = colors.ink,
    ) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Kotak catatan berwarna lime (".note.lime"), mis. "Terkunci karena 5 kali salah password."
 * Bagian tebal ditulis lewat AnnotatedString.
 */
@Composable
fun LimeNote(text: AnnotatedString, icon: ImageVector, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.accent,
        contentColor = colors.onLime,
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.onAccent)
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Pita pesan di atas form (".banner"): hijau sage untuk kabar baik
 * (mis. "Anda sudah keluar"), merah muda untuk error (mis. password salah).
 */
@Composable
fun Banner(text: String, isError: Boolean, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (isError) colors.dangerSoft else colors.sage,
        contentColor = if (isError) colors.danger else colors.onSage,
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(text, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
        }
    }
}
