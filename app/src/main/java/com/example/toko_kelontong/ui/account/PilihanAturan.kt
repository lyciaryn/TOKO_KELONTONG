package com.example.toko_kelontong.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
import com.example.toko_kelontong.ui.theme.softShadow

/** Pilihan cepat di Pengaturan, sama dengan chip di prototype. */
object PilihanAturan {
    val stokMinimum = listOf(3.0, 5.0, 10.0, 15.0)
    val batasTransaksiBesar = listOf(100_000.0, 250_000.0, 500_000.0, 1_000_000.0)

    fun labelStok(nilai: Double) = "≤ ${formatQuantity(nilai)}"

    fun labelBatas(nilai: Double) = formatRupiah(nilai)

    /**
     * Nilai di server bisa saja bukan salah satu chip (mis. diisi seeder). Kalau begitu nilainya
     * disebut di keterangan supaya pemilik tetap tahu angka yang sedang berlaku.
     */
    fun keterangan(dasar: String, nilai: Double?, pilihan: List<Double>, label: (Double) -> String): String =
        if (nilai == null || nilai in pilihan) dasar else "Sekarang ${label(nilai)}. $dasar"
}

/** Kartu putih berisi label, deretan chip, dan keterangan (".set-card" di prototype). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun KartuPilihanAturan(
    judul: String,
    pilihan: List<Double>,
    terpilih: Double?,
    label: (Double) -> String,
    keterangan: String,
    onPilih: (Double) -> Unit,
) {
    val colors = FavrTheme.colors
    val shape = MaterialTheme.shapes.large
    Surface(Modifier.fillMaxWidth().kaca(shape), shape = shape, color = Color.Transparent) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(judul, style = MaterialTheme.typography.labelLarge, color = colors.ink2)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pilihan.forEach { nilai ->
                    val aktif = nilai == terpilih
                    Surface(
                        onClick = { if (!aktif) onPilih(nilai) },
                        enabled = terpilih != null,
                        shape = MaterialTheme.shapes.small,
                        color = if (aktif) colors.ink else colors.card,
                        contentColor = if (aktif) colors.card else colors.ink,
                        border = if (aktif) null else BorderStroke(1.dp, colors.line),
                    ) {
                        Text(label(nilai), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                    }
                }
            }
            Text(keterangan, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
        }
    }
}
