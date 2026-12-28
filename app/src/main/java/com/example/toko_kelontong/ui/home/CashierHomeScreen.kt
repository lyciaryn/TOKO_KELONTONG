package com.example.toko_kelontong.ui.home

import androidx.compose.ui.graphics.Color
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.tepiCahaya
import com.example.toko_kelontong.ui.theme.kaca
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.RentangBeranda
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.LimeNote
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SmallButtonStyle
import com.example.toko_kelontong.ui.history.TransactionRow
import com.example.toko_kelontong.ui.kas.KartuTutupKas
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme

@Composable
fun CashierHomeScreen(
    nama: String?,
    viewModel: HomeViewModel,
    onOpenTab: (route: String) -> Unit,
    onOpenTutupKas: () -> Unit,
    onOpenTransaksi: (id: Int) -> Unit,
    onOpenNotifikasi: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val rentang by viewModel.rentang.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.load() }

    HomeLayout(
        nama = nama,
        state = state,
        isRefreshing = isRefreshing,
        belumDibaca = (state as? UiState.Success)?.data?.belumDibaca ?: 0,
        onOpenNotifikasi = onOpenNotifikasi,
        onAvatarClick = { onOpenTab(Routes.ACCOUNT) },
        onRetry = { viewModel.load() },
        onRefresh = { viewModel.load(fromPull = true) },
    ) { data, _ ->
        Column {
            DateLine(listOfNotNull(HomeMath.dateLine(withYear = false), data.namaToko?.let { "Shift $it" }).joinToString(" · "))
            data.status?.let { StorePill(it) }
            RentangChips(rentang, data.label.takeIf { rentang.kunci == RentangBeranda.KUSTOM }, viewModel::pilihRentang)
            Spacer(Modifier.height(12.dp))
            HeroCard(
                label = "Penjualan Anda · ${data.label}",
                amount = formatRupiah(data.omzet),
                extra = { DeltaLine(data.pembanding.persen, data.pembanding.label) },
                stats = listOf(
                    "Transaksi" to data.jumlahTransaksi.toString(),
                    "Item terjual" to formatQuantity(data.itemTerjual),
                ),
                moreStats = listOf(
                    "Rata-rata per transaksi" to formatRupiah(data.rataRataTransaksi),
                    "Rata-rata per hari" to formatRupiah(data.rataRataHarian),
                ),
            )
            // Status belum diketahui dianggap buka; server tetap menolak transaksi kalau toko tutup.
            StartTransactionButton(tutup = data.status?.takeIf { !it.buka }, onClick = { onOpenTab(Routes.CASHIER) })
        }

        KartuTutupKas(data.tutupKas, onClick = onOpenTutupKas)

        if (data.jumlahStokMenipis > 0) {
            LimeNote(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("${data.jumlahStokMenipis} produk hampir habis.")
                    }
                    append(" Kabari pemilik toko supaya segera belanja stok.")
                },
                icon = FavrIcons.Alert,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenTab(Routes.PRODUCTS) },
            )
        }

        SalesChartCard("Grafik penjualan Anda", data.grafik, HomeMath.chartSummary(data))
        KartuMetodePembayaran(data.perMetode, "${data.label} · ${data.jumlahTransaksi} transaksi")
        KartuTerlaris("Paling sering Anda jual", data.label, data.terlaris)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("Transaksi Anda · ${data.label}") {
                SmallButton("Semua", onClick = { onOpenTab(Routes.HISTORY) }, style = SmallButtonStyle.Outline)
            }
            if (data.transaksiTerbaru.isEmpty()) {
                Text("Belum ada transaksi di rentang ini.", style = MaterialTheme.typography.bodyMedium, color = FavrTheme.colors.ink2)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                data.transaksiTerbaru.forEach { TransactionRow(it, showCashier = false, onClick = { onOpenTransaksi(it.id) }) }
            }
        }
    }
}

/**
 * ".cta": tombol lime besar "Mulai transaksi" yang membuka tab Kasir.
 * Saat toko tutup ([tutup] terisi), tombol berubah jadi kartu putih "Toko sedang tutup" dengan ikon gembok;
 * tab Kasir tetap bisa dibuka untuk melihat produk.
 */
@Composable
private fun StartTransactionButton(tutup: StatusToko?, onClick: () -> Unit) {
    val colors = FavrTheme.colors
    if (tutup != null) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = FavrDimens.sectionSpacing)
                .kaca(RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            contentColor = colors.ink,
        ) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    Modifier
                        .size(50.dp)
                        .background(colors.paper, RoundedCornerShape(17.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(FavrIcons.Lock, contentDescription = null, tint = colors.ink2, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text("Toko sedang tutup", style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp))
                    Text(HomeMath.closedCtaSubtitle(tutup.keterangan), style = MaterialTheme.typography.bodySmall, color = colors.ink3)
                }
                Icon(FavrIcons.ChevR, contentDescription = null, modifier = Modifier.size(22.dp), tint = colors.ink3)
            }
        }
        return
    }
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = FavrDimens.sectionSpacing)
            .tepiCahaya(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = colors.accent,
        contentColor = colors.onAccent,
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .size(50.dp)
                    .background(colors.onAccent, RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(FavrIcons.Scan, contentDescription = null, tint = colors.accent, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("Mulai transaksi", style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp))
                Text(
                    "Scan barcode atau pilih produk",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onLime,
                )
            }
            Icon(FavrIcons.ChevR, contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}
