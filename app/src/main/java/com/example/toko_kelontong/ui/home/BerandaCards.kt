package com.example.toko_kelontong.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.data.model.MetodeBeranda
import com.example.toko_kelontong.data.model.PenjualanKasir
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ProdukLaris
import com.example.toko_kelontong.data.model.RentangBeranda
import com.example.toko_kelontong.ui.catalog.photoUrl
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.isoToDisplay
import com.example.toko_kelontong.ui.common.isoToMillis
import com.example.toko_kelontong.ui.common.millisToIso
import com.example.toko_kelontong.ui.common.todayIso
import com.example.toko_kelontong.ui.components.InitialAvatar
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SmallButtonStyle
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.report.CardHeader
import com.example.toko_kelontong.ui.report.ReportCard
import com.example.toko_kelontong.ui.theme.LarisTheme

/** Rentang kustom paling panjang, sama dengan aturan di API. */
private const val MAKS_HARI_KUSTOM = 90
private const val SATU_HARI_MS = 86_400_000L

/**
 * Deretan chip ".krange": Hari ini, Kemarin, 7 hari, 30 hari, Bulan ini, Kustom.
 * Chip Kustom membuka pemilih rentang tanggal; setelah dipilih, labelnya diganti rentangnya.
 */
@Composable
fun RentangChips(terpilih: RentangBeranda, labelKustom: String?, onPilih: (RentangBeranda) -> Unit) {
    var pilihKustom by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RentangBeranda.PILIHAN.forEach { (kunci, label) ->
            val kustom = kunci == RentangBeranda.KUSTOM
            Chip(
                label = if (kustom && terpilih.kunci == kunci && labelKustom != null) labelKustom else label,
                aktif = terpilih.kunci == kunci,
                ikonKalender = kustom,
                onClick = { if (kustom) pilihKustom = true else onPilih(RentangBeranda(kunci)) },
            )
        }
    }
    if (pilihKustom) {
        DialogRentangKustom(
            awal = terpilih.takeIf { it.kunci == RentangBeranda.KUSTOM },
            onBatal = { pilihKustom = false },
            onPilih = {
                pilihKustom = false
                onPilih(it)
            },
        )
    }
}

@Composable
private fun Chip(label: String, aktif: Boolean, ikonKalender: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (aktif) colors.ink else colors.card,
        contentColor = if (aktif) colors.card else colors.ink,
        border = if (aktif) null else BorderStroke(1.dp, colors.line),
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (ikonKalender) Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp))
        }
    }
}

/** Pilih tanggal mulai dan selesai, tidak boleh melewati hari ini, maksimal 90 hari. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogRentangKustom(awal: RentangBeranda?, onBatal: () -> Unit, onPilih: (RentangBeranda) -> Unit) {
    val hariIni = isoToMillis(todayIso()) ?: 0L
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = awal?.dari?.let(::isoToMillis) ?: (hariIni - 6 * SATU_HARI_MS),
        initialSelectedEndDateMillis = awal?.sampai?.let(::isoToMillis) ?: hariIni,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= hariIni
        },
    )
    val mulai = state.selectedStartDateMillis
    val selesai = state.selectedEndDateMillis
    val terlaluPanjang = mulai != null && selesai != null && (selesai - mulai) / SATU_HARI_MS >= MAKS_HARI_KUSTOM

    DatePickerDialog(
        onDismissRequest = onBatal,
        confirmButton = {
            TextButton(
                enabled = mulai != null && selesai != null && !terlaluPanjang,
                onClick = { onPilih(RentangBeranda(RentangBeranda.KUSTOM, millisToIso(mulai!!), millisToIso(selesai!!))) },
            ) { Text("Terapkan") }
        },
        dismissButton = { TextButton(onClick = onBatal) { Text("Batal") } },
    ) {
        DateRangePicker(
            state = state,
            modifier = Modifier.weight(1f),
            title = {
                Column(Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Rentang kustom")
                    Text(
                        if (terlaluPanjang) "Rentang maksimal $MAKS_HARI_KUSTOM hari." else "Pilih tanggal mulai dan selesai, maksimal $MAKS_HARI_KUSTOM hari.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (terlaluPanjang) LarisTheme.colors.danger else Color.Unspecified,
                    )
                }
            },
        )
    }
}

private fun warnaMetode(metode: String, sage: Color, mist: Color, lime: Color): Color = when (metode) {
    "transfer" -> mist
    "qris" -> lime
    else -> sage
}

private fun labelMetode(metode: String) = when (metode) {
    "transfer" -> "Transfer"
    "qris" -> "QRIS"
    else -> "Tunai"
}

/** Kartu "Metode pembayaran": bilah berwarna sesuai porsi omzet, lalu legenda tiap metode. */
@Composable
fun KartuMetodePembayaran(perMetode: List<MetodeBeranda>, subtitle: String) {
    val colors = LarisTheme.colors
    val porsi = HomeMath.shares(perMetode.map { it.total })
    ReportCard {
        CardHeader("Metode pembayaran", subtitle)
        Row(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(colors.track, RoundedCornerShape(6.dp)),
        ) {
            perMetode.forEachIndexed { i, m ->
                if (porsi[i] > 0f) {
                    Box(
                        Modifier
                            .weight(porsi[i])
                            .height(12.dp)
                            .background(warnaMetode(m.metode, colors.sage, colors.mist, colors.accent), RoundedCornerShape(6.dp)),
                    )
                }
            }
        }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            perMetode.forEach { m ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(9.dp).background(warnaMetode(m.metode, colors.sage, colors.mist, colors.accent), CircleShape))
                        Text(labelMetode(m.metode), style = MaterialTheme.typography.labelMedium, color = colors.ink2)
                    }
                    Text(formatRupiah(m.total), style = MaterialTheme.typography.titleSmall)
                    Text("${m.jumlah} trx", style = MaterialTheme.typography.labelSmall, color = colors.ink3)
                }
            }
        }
    }
}

/** Kartu "Penjualan per kasir" (pemilik): bilah sepanjang omzet dibanding kasir teratas. */
@Composable
fun KartuPerKasir(perKasir: List<PenjualanKasir>, subtitle: String, onOpenKasir: () -> Unit) {
    val colors = LarisTheme.colors
    val teratas = perKasir.firstOrNull()?.total?.takeIf { it > 0 } ?: 1.0
    ReportCard {
        CardHeader("Penjualan per kasir", subtitle) {
            SmallButton("Kasir", onClick = onOpenKasir, style = SmallButtonStyle.Outline, icon = Icons.Outlined.Group)
        }
        if (perKasir.isEmpty()) {
            Text("Belum ada transaksi di rentang ini.", style = MaterialTheme.typography.bodyMedium, color = colors.ink2)
        }
        perKasir.forEachIndexed { i, k ->
            Row(
                Modifier.padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                InitialAvatar(nama = k.nama, toneKey = i, size = 30.dp)
                Column(Modifier.weight(1f)) {
                    Text(k.nama, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Bilah((k.total / teratas).toFloat())
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatRupiah(k.total), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = colors.ink2)
                    Text("${k.jumlah} trx", style = MaterialTheme.typography.labelSmall, color = colors.ink3)
                }
            }
        }
    }
}

/** ".rank": peringkat 1-3, bilah hijau sepanjang qty dibanding peringkat pertama. */
@Composable
fun KartuTerlaris(title: String, subtitle: String, products: List<ProdukLaris>) {
    val colors = LarisTheme.colors
    val topQty = products.firstOrNull()?.qty?.takeIf { it > 0 } ?: 1.0
    ReportCard {
        CardHeader(title, subtitle)
        if (products.isEmpty()) {
            Text("Belum ada penjualan di rentang ini.", style = MaterialTheme.typography.bodyMedium, color = colors.ink2)
        }
        products.forEachIndexed { index, product ->
            Row(
                Modifier.padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(26.dp)
                        .background(if (index == 0) colors.accent else colors.paper, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                        color = colors.onAccent,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(product.nama, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Bilah((product.qty / topQty).toFloat())
                }
                Text(
                    "${formatQuantity(product.qty)} ${product.satuan}",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold),
                    color = colors.ink2,
                )
            }
        }
    }
}

/** Kartu "Segera kedaluwarsa" (pemilik): produk yang kedaluwarsa dalam 30 hari. Tidak tampil kalau kosong. */
@Composable
fun KartuKedaluwarsa(products: List<Product>) {
    if (products.isEmpty()) return
    val colors = LarisTheme.colors
    val hariIni = todayIso()
    ReportCard {
        CardHeader("Segera kedaluwarsa", "30 hari ke depan") {
            StatusPill("${products.size} produk", PillTone.Warning)
        }
        products.forEachIndexed { index, p ->
            if (index > 0) HorizontalDivider(color = colors.line)
            val sisa = HomeMath.daysUntil(p.kedaluwarsa, hariIni) ?: 0
            Row(
                Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Thumbnail(Icons.Outlined.Inventory2, toneKey = p.category?.id ?: 0, imageUrl = p.photoUrl(), size = 42.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(p.nama, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${isoToDisplay(p.kedaluwarsa.orEmpty().take(10))} · sisa ${formatQuantity(p.stok)} ${p.satuan?.nama.orEmpty().lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.ink3,
                    )
                }
                StatusPill(HomeMath.expiryPill(sisa), if (sisa <= 7) PillTone.Critical else PillTone.Warning)
            }
        }
    }
}

@Composable
private fun Bilah(porsi: Float) {
    val colors = LarisTheme.colors
    Box(
        Modifier
            .padding(top = 6.dp)
            .fillMaxWidth()
            .height(6.dp)
            .background(colors.paper, RoundedCornerShape(4.dp)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(porsi.coerceIn(0f, 1f))
                .height(6.dp)
                .background(colors.sage, RoundedCornerShape(4.dp)),
        )
    }
}
