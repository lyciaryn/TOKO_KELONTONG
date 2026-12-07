package com.example.toko_kelontong.ui.kas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.data.model.TutupKasHariIni
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlin.math.abs

/**
 * Kartu di Beranda (closingCard di prototype). Belum ditutup: kabut. Sudah ditutup dan pas: hijau.
 * Sudah ditutup dengan selisih: lime, beserta catatannya. [data] null kalau gagal dimuat.
 */
@Composable
fun KartuTutupKas(data: TutupKasHariIni?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val kas = data?.tutupKas
    val (latar, isi) = when {
        kas == null -> colors.mist to colors.onMist
        kas.selisih != 0.0 -> colors.accent to colors.onLime
        else -> colors.sage to colors.onSage
    }
    val judul = if (kas == null) "Tutup kas hari ini" else "Kas hari ini sudah ditutup"
    val keterangan = when {
        kas == null && data != null ->
            "Hitung uang di laci dan cocokkan dengan penjualan tunai ${formatRupiah(data.penjualan.tunai)}."
        kas == null -> "Hitung uang di laci dan cocokkan dengan penjualan tunai."
        kas.selisih != 0.0 -> listOfNotNull(
            "Selisih ${if (kas.selisih > 0) "lebih" else "kurang"} ${formatRupiah(abs(kas.selisih))}",
            kas.catatan,
        ).joinToString(" · ")
        else -> "Uang di laci cocok dengan catatan."
    }

    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = latar, contentColor = isi) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.onAccent)
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = colors.onAccent)) { append(judul) }
                    append("\n")
                    append(keterangan)
                },
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}
