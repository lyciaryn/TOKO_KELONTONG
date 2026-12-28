package com.example.toko_kelontong.ui.home

import com.example.toko_kelontong.ui.theme.FavrDimens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.RentangBeranda
import com.example.toko_kelontong.ui.catalog.DataTab
import com.example.toko_kelontong.ui.catalog.photoUrl
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SmallButtonStyle
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.kas.KartuTutupKas
import com.example.toko_kelontong.ui.navigation.Routes
import com.example.toko_kelontong.ui.report.CardHeader
import com.example.toko_kelontong.ui.report.ReportCard
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import kotlinx.coroutines.launch


@Composable
fun OwnerHomeScreen(
    nama: String?,
    viewModel: HomeViewModel,
    onOpenTab: (route: String) -> Unit,
    onAddProduct: () -> Unit,
    onIsiStok: (id: Int) -> Unit,
    onOpenData: (DataTab) -> Unit,
    onOpenJamOperasional: () -> Unit,
    onOpenTutupKas: () -> Unit,
    onOpenNotifikasi: () -> Unit,
    onOpenKelolaKasir: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val rentang by viewModel.rentang.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    // Ambil data setiap kali tab Beranda tampil (termasuk kembali dari tab lain).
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
    ) { data, scroll ->
        val scope = rememberCoroutineScope()
        // Posisi kartu "Stok menipis" di dalam kolom, untuk tile "Stok menipis".
        var lowStockY by remember { mutableIntStateOf(0) }

        Column {
            DateLine(listOfNotNull(HomeMath.dateLine(), data.namaToko).joinToString(" · "))
            data.status?.let { StorePill(it, onClick = onOpenJamOperasional) }
            RentangChips(rentang, data.label.takeIf { rentang.kunci == RentangBeranda.KUSTOM }, viewModel::pilihRentang)
            Spacer(Modifier.height(12.dp))
            HeroCard(
                label = "Omzet · ${data.label}",
                amount = formatRupiah(data.omzet),
                extra = { DeltaLine(data.pembanding.persen, data.pembanding.label) },
                stats = listOf(
                    "Laba kotor" to formatRupiah(data.laba ?: 0.0),
                    "Rata-rata per transaksi" to formatRupiah(data.rataRataTransaksi),
                ),
            )
            Row(Modifier.padding(top = FavrDimens.tileSpacing), horizontalArrangement = Arrangement.spacedBy(FavrDimens.tileSpacing)) {
                val colors = FavrTheme.colors
                StatTile(data.jumlahTransaksi.toString(), "Transaksi", colors.mist) { onOpenTab(Routes.HISTORY) }
                StatTile(formatQuantity(data.itemTerjual), "Item terjual", colors.sage)
                StatTile(data.stokMenipis.size.toString(), "Stok menipis", colors.accent) {
                    scope.launch { scroll.animateScrollTo(lowStockY) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(FavrDimens.tileSpacing)) {
            QuickAction(FavrIcons.Plus, "Tambah produk", onAddProduct)
            QuickAction(FavrIcons.Upload, "Impor Excel") { onOpenData(DataTab.Impor) }
            QuickAction(FavrIcons.Download, "Ekspor laporan") { onOpenData(DataTab.Ekspor) }
            QuickAction(FavrIcons.Wallet, "Tutup kas", onOpenTutupKas)
        }
        KartuTutupKas(data.tutupKas, onClick = onOpenTutupKas)
        SalesChartCard("Grafik penjualan", data.grafik, HomeMath.chartSummary(data))
        KartuMetodePembayaran(data.perMetode, "${data.label} · ${data.jumlahTransaksi} transaksi")
        KartuPerKasir(data.perKasir, data.label, onOpenKelolaKasir)
        LowStockCard(
            products = data.stokMenipis,
            onRestock = onIsiStok,
            modifier = Modifier.onGloballyPositioned { lowStockY = it.positionInParent().y.toInt() },
        )
        KartuKedaluwarsa(data.segeraKedaluwarsa)
        KartuTerlaris("Produk terlaris", data.label, data.terlaris)
    }
}

@Composable
private fun LowStockCard(products: List<Product>, onRestock: (Int) -> Unit, modifier: Modifier = Modifier) {
    ReportCard(modifier) {
        CardHeader("Stok menipis", "Kondisi stok saat ini, di bawah stok minimum tiap produk.") {
            StatusPill("${products.size} produk", PillTone.Warning)
        }
        if (products.isEmpty()) {
            Text("Semua stok aman.", style = MaterialTheme.typography.bodyMedium, color = FavrTheme.colors.ink2)
        }
        products.forEachIndexed { index, product ->
            if (index > 0) HorizontalDivider(color = FavrTheme.colors.line)
            LowStockRow(product, onRestock = { onRestock(product.id) })
        }
    }
}

/** ".lowrow": foto kecil, nama, sisa stok, tombol "Isi stok" (hitam kalau stok sudah habis). */
@Composable
private fun LowStockRow(product: Product, onRestock: () -> Unit) {
    val habis = product.stokHabis || product.stok <= 0
    val satuan = product.satuan?.nama?.lowercase().orEmpty()
    Row(
        Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Thumbnail(
            fallbackIcon = FavrIcons.Box,
            toneKey = product.category?.id ?: 0,
            imageUrl = product.photoUrl(),
            size = 42.dp,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(product.nama, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                (if (habis) "Stok habis" else "Sisa ${formatQuantity(product.stok)} $satuan") +
                    " · min ${formatQuantity(product.stokMinimum)} $satuan",
                style = MaterialTheme.typography.bodySmall,
                color = FavrTheme.colors.ink3,
            )
        }
        SmallButton(
            text = "Isi stok",
            onClick = onRestock,
            style = if (habis) SmallButtonStyle.Ink else SmallButtonStyle.Outline,
        )
    }
}
