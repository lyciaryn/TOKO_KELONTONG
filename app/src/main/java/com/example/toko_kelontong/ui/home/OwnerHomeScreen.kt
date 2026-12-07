package com.example.toko_kelontong.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Dashboard
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ProdukLaris
import com.example.toko_kelontong.ui.catalog.DataTab
import com.example.toko_kelontong.ui.catalog.photoUrl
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
import com.example.toko_kelontong.ui.theme.LarisTheme
import kotlinx.coroutines.launch

/** Jumlah baris stok menipis yang langsung tampil; sisanya dibuka dengan tombol. */
private const val LOW_STOCK_PREVIEW = 5

@Composable
fun OwnerHomeScreen(
    nama: String?,
    viewModel: HomeViewModel<Dashboard>,
    onOpenTab: (route: String) -> Unit,
    onAddProduct: () -> Unit,
    onIsiStok: (id: Int) -> Unit,
    onOpenData: (DataTab) -> Unit,
    onOpenJamOperasional: () -> Unit,
    onOpenTutupKas: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    // Ambil data setiap kali tab Beranda tampil (termasuk kembali dari tab lain).
    LaunchedEffect(Unit) { viewModel.load() }

    HomeLayout(
        nama = nama,
        state = state,
        isRefreshing = isRefreshing,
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
            HeroCard(
                label = "Omzet hari ini",
                amount = formatRupiah(data.omzet),
                extra = { DeltaLine(HomeMath.percentChange(data.omzet, data.omzetKemarin)) },
                stats = listOf(
                    "Laba kotor" to formatRupiah(data.laba),
                    "Rata-rata per transaksi" to formatRupiah(HomeMath.average(data.omzet, data.jumlahTransaksi)),
                ),
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val colors = LarisTheme.colors
                StatTile(data.jumlahTransaksi.toString(), "Transaksi", colors.mist) { onOpenTab(Routes.HISTORY) }
                StatTile(formatQuantity(data.itemTerjual), "Item terjual", colors.sage)
                StatTile(data.stokMenipis.size.toString(), "Stok menipis", colors.accent) {
                    scope.launch { scroll.animateScrollTo(lowStockY) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickAction(Icons.Outlined.Add, "Tambah produk", onAddProduct)
            QuickAction(Icons.Outlined.FileUpload, "Impor Excel") { onOpenData(DataTab.Impor) }
            QuickAction(Icons.Outlined.FileDownload, "Ekspor laporan") { onOpenData(DataTab.Ekspor) }
            QuickAction(Icons.Outlined.AccountBalanceWallet, "Tutup kas", onOpenTutupKas)
        }
        KartuTutupKas(data.tutupKas, onClick = onOpenTutupKas)
        SalesChartCard(data.grafik)
        LowStockCard(
            products = data.stokMenipis,
            onRestock = onIsiStok,
            modifier = Modifier.onGloballyPositioned { lowStockY = it.positionInParent().y.toInt() },
        )
        TopProductsCard(data.terlaris7Hari)
    }
}

@Composable
private fun LowStockCard(products: List<Product>, onRestock: (Int) -> Unit, modifier: Modifier = Modifier) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val visible = if (showAll) products else products.take(LOW_STOCK_PREVIEW)

    ReportCard(modifier) {
        CardHeader("Stok menipis", "Sudah di bawah stok minimum. Saatnya belanja.") {
            StatusPill("${products.size} produk", PillTone.Warning)
        }
        if (products.isEmpty()) {
            Text("Semua stok aman.", style = MaterialTheme.typography.bodyMedium, color = LarisTheme.colors.ink2)
        }
        visible.forEachIndexed { index, product ->
            if (index > 0) HorizontalDivider(color = LarisTheme.colors.line)
            LowStockRow(product, onRestock = { onRestock(product.id) })
        }
        if (products.size > LOW_STOCK_PREVIEW) {
            TextButton(onClick = { showAll = !showAll }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showAll) "Tampilkan lebih sedikit" else "Tampilkan semua ${products.size} produk")
            }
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
            fallbackIcon = Icons.Outlined.Inventory2,
            toneKey = product.category?.id ?: 0,
            imageUrl = product.photoUrl(),
            size = 42.dp,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(product.nama, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                if (habis) "Stok habis" else "Sisa ${formatQuantity(product.stok)} $satuan",
                style = MaterialTheme.typography.bodySmall,
                color = LarisTheme.colors.ink3,
            )
        }
        SmallButton(
            text = "Isi stok",
            onClick = onRestock,
            style = if (habis) SmallButtonStyle.Ink else SmallButtonStyle.Outline,
        )
    }
}

/** ".rank": peringkat 1-3, bilah hijau sepanjang qty dibanding peringkat pertama. */
@Composable
private fun TopProductsCard(products: List<ProdukLaris>) {
    val colors = LarisTheme.colors
    val topQty = products.firstOrNull()?.qty?.takeIf { it > 0 } ?: 1.0

    ReportCard {
        CardHeader("Produk terlaris", "7 hari terakhir")
        if (products.isEmpty()) {
            Text("Belum ada penjualan 7 hari terakhir.", style = MaterialTheme.typography.bodyMedium, color = colors.ink2)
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
                    Box(
                        Modifier
                            .padding(top = 6.dp)
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(colors.paper, RoundedCornerShape(4.dp)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((product.qty / topQty).toFloat().coerceIn(0f, 1f))
                                .height(6.dp)
                                .background(colors.sage, RoundedCornerShape(4.dp)),
                        )
                    }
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
