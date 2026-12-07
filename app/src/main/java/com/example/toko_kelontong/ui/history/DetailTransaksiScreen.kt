package com.example.toko_kelontong.ui.history

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.model.TransactionItem
import com.example.toko_kelontong.ui.cashier.CashierCard
import com.example.toko_kelontong.ui.cashier.SummaryRow
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.LarisTheme

/** Layar "Detail transaksi": struk lengkap + tombol bagikan di pojok kanan atas. */
@Composable
fun DetailTransaksiScreen(viewModel: DetailTransaksiViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val trx = (state as? UiState.Success)?.data

    ScreenLayout(
        title = "Detail transaksi",
        subtitle = trx?.nomor,
        isSubtitleLoading = state is UiState.Loading,
        onBack = onBack,
        actions = {
            if (trx != null) SquareIconButton(Icons.Outlined.Share, "Bagikan struk", { bagikanStruk(context, trx) })
        },
    ) {
        when (val s = state) {
            is UiState.Error -> ErrorState(s.message, viewModel::muat)
            is UiState.Success -> ScreenScrollColumn {
                KartuStruk(s.data)
                s.data.labaKotor?.let { CatatanLaba(it, s.data.jumlahItem) }
            }
            else -> ScreenScrollColumn {
                SkeletonBlock(
                    rememberSkeletonColor(),
                    Modifier
                        .fillMaxWidth()
                        .height(460.dp),
                )
            }
        }
    }
}

/** Membuka lembar bagikan Android (WhatsApp, SMS, salin, dst.) berisi teks struk. */
private fun bagikanStruk(context: Context, trx: Transaction) {
    val kirim = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Struk ${trx.nomor}")
        putExtra(Intent.EXTRA_TEXT, Struk.teks(trx))
    }
    context.startActivity(Intent.createChooser(kirim, "Bagikan struk"))
}

@Composable
private fun KartuStruk(trx: Transaction) {
    val colors = LarisTheme.colors
    CashierCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KepalaStruk(trx)
            HorizontalDivider(color = colors.line)
            SummaryRow("No. transaksi", trx.nomor)
            SummaryRow("Waktu", formatTanggalJam(trx.waktu))
            SummaryRow("Kasir", trx.kasir.nama)
            HorizontalDivider(color = colors.line)
            trx.items.forEach { BarisItem(it) }
            HorizontalDivider(color = colors.line)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total", style = MaterialTheme.typography.titleMedium, color = colors.ink2)
                Text(formatRupiah(trx.total), style = MaterialTheme.typography.headlineMedium)
            }
            SummaryRow(Struk.labelMetode(trx), formatRupiah(trx.uangDiterima))
            SummaryRow("Kembalian", formatRupiah(trx.kembalian))
            trx.catatan?.takeIf { it.isNotBlank() }?.let {
                Text("Catatan: $it", style = MaterialTheme.typography.bodySmall, color = colors.ink2)
            }
            Text(
                "Terima kasih sudah berbelanja",
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink3,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun KepalaStruk(trx: Transaction) {
    val toko = trx.toko
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Thumbnail(Icons.Outlined.Storefront, toneKey = 0, imageUrl = toko.logoUrl, size = 48.dp)
        Text(toko.namaToko.orEmpty(), style = MaterialTheme.typography.titleMedium)
        val kontak = listOfNotNull(toko.alamat, toko.noWhatsapp).filter { it.isNotBlank() }.joinToString(" · ")
        if (kontak.isNotEmpty()) {
            Text(kontak, style = MaterialTheme.typography.bodySmall, color = LarisTheme.colors.ink3, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun BarisItem(item: TransactionItem) {
    val colors = LarisTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.namaProduk.orEmpty(), style = MaterialTheme.typography.titleSmall)
            Text("${Struk.jumlah(item)} ${formatRupiah(item.hargaSatuan)}", style = MaterialTheme.typography.bodySmall, color = colors.ink3)
        }
        Text(formatRupiah(item.subtotal), style = MaterialTheme.typography.titleSmall)
    }
}

/** Hanya untuk pemilik: server tidak mengirim laba_kotor ke kasir. */
@Composable
private fun CatatanLaba(laba: Double, jumlahItem: Double) {
    val colors = LarisTheme.colors
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = colors.sage, contentColor = colors.onSage) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Outlined.TrendingUp, null, Modifier.size(18.dp))
            Text(
                "Laba kotor transaksi ini ${formatRupiah(laba)} dari ${formatQuantity(jumlahItem)} item.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
