package com.example.toko_kelontong.ui.history

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.model.TransactionItem
import com.example.toko_kelontong.ui.cashier.SummaryRow
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.JenisToast
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Layar "Detail transaksi": struk lengkap + tombol bagikan di pojok kanan atas. */
@Composable
fun DetailTransaksiScreen(viewModel: DetailTransaksiViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val toast = LocalToast.current
    // Mencegah ketukan ganda selama PDF dibuat.
    var menyiapkan by remember { mutableStateOf(false) }
    val trx = (state as? UiState.Success)?.data

    ScreenLayout(
        title = "Detail transaksi",
        subtitle = trx?.nomor,
        isSubtitleLoading = state is UiState.Loading,
        onBack = onBack,
        actions = {
            if (trx != null) {
                SquareIconButton(LarisIcons.Share, "Bagikan struk", {
                    if (!menyiapkan) {
                        menyiapkan = true
                        scope.launch {
                            runCatching { bagikanStruk(context, trx) }
                                .onFailure { toast.tampilkan("PDF struk gagal dibuat. Coba lagi.", JenisToast.Error) }
                            menyiapkan = false
                        }
                    }
                })
            }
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

/**
 * Buat PDF struk (di thread latar), lalu buka lembar bagikan Android (WhatsApp, email, Drive, dst.).
 * Berkasnya dibagikan lewat FileProvider, jadi aplikasi tujuan hanya mendapat izin baca sementara.
 */
private suspend fun bagikanStruk(context: Context, trx: Transaction) {
    val berkas = withContext(Dispatchers.IO) { StrukPdf.buat(context, trx) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", berkas)
    val kirim = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Struk ${trx.nomor}")
        clipData = ClipData.newRawUri(berkas.name, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(kirim, "Bagikan struk"))
}

/**
 * ".receipt": kertas struk putih, sudut atas membulat, tepi bawah bergerigi (".rc-edge"),
 * lalu barcode nomor transaksi di bagian bawah.
 */
@Composable
private fun KartuStruk(trx: Transaction) {
    val colors = LarisTheme.colors
    Column {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.card, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KepalaStruk(trx)
            SummaryRow("No. transaksi", trx.nomor)
            SummaryRow("Waktu", formatTanggalJam(trx.waktu))
            SummaryRow("Kasir", trx.kasir.nama)
            GarisPutus()
            trx.items.forEach { BarisItem(it) }
            GarisPutus()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total", style = MaterialTheme.typography.titleMedium, color = colors.ink2)
                Text(formatRupiah(trx.total), style = MaterialTheme.typography.headlineMedium)
            }
            SummaryRow(Struk.labelMetode(trx), formatRupiah(trx.uangDiterima))
            SummaryRow("Kembalian", formatRupiah(trx.kembalian))
            trx.catatan?.takeIf { it.isNotBlank() }?.let {
                Text(
                    "Catatan: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .background(colors.paper, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }
            Text(
                "Terima kasih sudah berbelanja",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink2,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
            Barcode(trx.nomor)
        }
        TepiGerigi(colors.card)
    }
}

/** Garis putus-putus pemisah (".dash"). */
@Composable
private fun GarisPutus() {
    val warna = LarisTheme.colors.line
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(1.5.dp),
    ) {
        drawLine(
            warna, Offset(0f, size.height / 2), Offset(size.width, size.height / 2),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
        )
    }
}

/** ".rc-edge": deretan setengah lingkaran di bawah kertas, seperti struk yang disobek. */
@Composable
private fun TepiGerigi(warna: Color) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(12.dp),
    ) {
        val lebarGigi = 16.dp.toPx()
        val jari = 6.5.dp.toPx()
        val lubang = Path().apply {
            var x = lebarGigi / 2
            while (x - jari < size.width) {
                addOval(Rect(Offset(x, size.height), jari))
                x += lebarGigi
            }
        }
        clipPath(lubang, clipOp = ClipOp.Difference) { drawRect(warna) }
    }
}

/**
 * Barcode hiasan dari angka nomor transaksi, memakai pola yang sama dengan barcodeSVG() di prototype:
 * tiap digit jadi 4 lebar (batang, celah, batang, celah).
 */
@Composable
private fun Barcode(nomor: String) {
    val tinta = LarisTheme.colors.ink
    val pola = remember(nomor) { Struk.polaBarcode(nomor) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            Modifier
                .padding(top = 4.dp)
                .size(width = 200.dp, height = 40.dp),
        ) {
            val unit = size.width / (pola.sum() + 8)
            var x = 4 * unit
            pola.forEachIndexed { i, lebar ->
                if (i % 2 == 0) drawRect(tinta, Offset(x, 0f), Size(lebar * unit, size.height))
                x += lebar * unit
            }
        }
        Text(
            nomor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.Bold),
            color = LarisTheme.colors.ink3,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** ".rc-head": logo toko dalam kotak hitam (ikon lime), nama, lalu alamat dan WhatsApp. */
@Composable
private fun KepalaStruk(trx: Transaction) {
    val toko = trx.toko
    val colors = LarisTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Thumbnail(LarisIcons.Store, toneKey = 0, imageUrl = toko.logoUrl, size = 42.dp, containerColor = colors.primary, iconTint = colors.primaryIcon)
        Text(toko.namaToko.orEmpty(), style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold), modifier = Modifier.padding(top = 4.dp))
        val kontak = listOfNotNull(toko.alamat, toko.noWhatsapp).filter { it.isNotBlank() }.joinToString(" · ")
        if (kontak.isNotEmpty()) {
            Text(kontak, style = MaterialTheme.typography.bodySmall, color = colors.ink3, textAlign = TextAlign.Center)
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
            Icon(LarisIcons.Trend, null, Modifier.size(18.dp))
            Text(
                "Laba kotor transaksi ini ${formatRupiah(laba)} dari ${formatQuantity(jumlahItem)} item.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
