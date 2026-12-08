package com.example.toko_kelontong.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.theme.LarisTheme

/** Tombol utama: latar gelap, teks terang (".btn.primary" di prototype). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Ikon kecil di sebelah kiri teks, mis. centang pada "Buat akun kasir". */
    leadingIcon: ImageVector? = null,
    /** Ikon kecil di sebelah kanan teks, mis. panah pada tombol Masuk. */
    trailingIcon: ImageVector? = null,
    /** Nominal di kotak kecil sebelah kanan (".btn-amt"), mis. "Lanjut bayar  [Rp55.500]". */
    amount: String? = null,
) {
    val colors = LarisTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        contentPadding = if (amount != null) PaddingValues(start = 18.dp, end = 10.dp) else ButtonDefaults.ContentPadding,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        if (amount == null) {
            IsiTombol(text, leadingIcon, trailingIcon, colors.primaryIcon)
        } else {
            Text(text, modifier = Modifier.weight(1f))
            Text(
                amount,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}

/** Tombol kedua: kotak putih bergaris tipis (".btn.ghost"), mis. "Batal" di lembar konfirmasi. */
@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = LarisTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = colors.card, contentColor = colors.ink),
        border = BorderStroke(1.5.dp, colors.line),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        IsiTombol(text, leadingIcon, null)
    }
}

/** Tombol berbahaya: merah muda dengan teks merah (".btn.danger"), mis. Keluar dan Hapus. */
@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val colors = LarisTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = colors.dangerSoft, contentColor = colors.danger),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        IsiTombol(text, leadingIcon, null)
    }
}

@Composable
private fun IsiTombol(
    text: String,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
    iconTint: Color = LocalContentColor.current,
) {
    if (leadingIcon != null) {
        Icon(leadingIcon, contentDescription = null, tint = iconTint, modifier = Modifier.padding(end = 8.dp).size(18.dp))
    }
    Text(text)
    if (trailingIcon != null) {
        Icon(trailingIcon, contentDescription = null, tint = iconTint, modifier = Modifier.padding(start = 6.dp).size(18.dp))
    }
}
