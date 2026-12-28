package com.example.toko_kelontong.ui.history

import androidx.compose.foundation.layout.PaddingValues
import com.example.toko_kelontong.ui.components.rememberStatusCari
import com.example.toko_kelontong.ui.components.TombolCari
import com.example.toko_kelontong.ui.components.BarisCari
import com.example.toko_kelontong.ui.theme.tepiCahaya
import com.example.toko_kelontong.ui.theme.kaca
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.example.toko_kelontong.data.model.HistoryRange
import com.example.toko_kelontong.data.model.HistoryRow
import com.example.toko_kelontong.data.model.HistorySummary
import com.example.toko_kelontong.data.repository.HistoryFilter
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SkeletonRow
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.softShadow

// Segmen tanpa ikon, sama dengan prototype.
private val rangeOptions = HistoryRange.entries.map { SegmentOption(it, it.label) }

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    isPemilik: Boolean,
    onExport: () -> Unit,
    onOpen: (idTransaksi: Int) -> Unit,
) {
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val items = viewModel.items.collectAsLazyPagingItems()
    val cari = rememberStatusCari(filter.search)

    ScreenLayout(
        title = "Riwayat",
        subtitle = if (isPemilik) "Semua transaksi toko" else "Hanya transaksi yang Anda catat",
        actions = {
            if (isPemilik) SquareIconButton(FavrIcons.Download, "Ekspor laporan", onExport)
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = FavrDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(FavrDimens.sectionSpacing),
        ) {
            // Tombol cari di samping pilihan rentang; kolomnya muncul di baris sendiri di bawahnya.
            Row(
                horizontalArrangement = Arrangement.spacedBy(FavrDimens.tileSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SegmentedControl(rangeOptions, filter.range, viewModel::onRangeChange, Modifier.weight(1f))
                TombolCari(cari, onHapus = { viewModel.onSearchChange("") }, label = "Cari transaksi")
            }
        }
        BarisCari(
            status = cari,
            value = filter.search,
            onValueChange = viewModel::onSearchChange,
            placeholder = "Cari nomor transaksi",
            jarak = PaddingValues(start = FavrDimens.screenPadding, end = FavrDimens.screenPadding, top = 2.dp),
        )
        HistoryResults(
            items = items,
            filter = filter,
            summary = summary,
            showCashier = isPemilik,
            onOpen = onOpen,
            modifier = Modifier
                .weight(1f)
                .padding(top = FavrDimens.itemSpacing),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryResults(
    items: LazyPagingItems<HistoryItem>,
    filter: HistoryFilter,
    summary: HistorySummary?,
    showCashier: Boolean,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = items.loadState.refresh
    val isEmpty = items.itemCount == 0

    PullToRefreshBox(
        isRefreshing = !isEmpty && refresh is LoadState.Loading,
        onRefresh = items::refresh,
        modifier = modifier.fillMaxWidth(),
    ) {
        when {
            refresh is LoadState.Error -> ErrorState(refresh.error.message.orEmpty(), items::refresh)
            !isEmpty -> HistoryList(items, summary, showCashier, onOpen)
            refresh is LoadState.NotLoading && items.loadState.append.endOfPaginationReached ->
                EmptyHistory(filter)
            else -> SkeletonList()
        }
    }
}

@Composable
private fun EmptyHistory(filter: HistoryFilter) {
    val search = filter.search.trim()
    if (search.isNotEmpty()) {
        EmptyState(
            icon = FavrIcons.Search,
            title = "Nomor tidak ditemukan",
            message = "Tidak ada transaksi dengan nomor “$search” di periode ini.",
        )
    } else {
        EmptyState(
            icon = FavrIcons.Receipt,
            title = "Belum ada transaksi",
            message = "Transaksi yang disimpan dari layar kasir akan muncul di sini.",
        )
    }
}

@Composable
private fun HistoryList(
    items: LazyPagingItems<HistoryItem>,
    summary: HistorySummary?,
    showCashier: Boolean,
    onOpen: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(FavrDimens.itemSpacing),
    ) {
        if (summary != null) {
            item(key = "summary", contentType = "summary") { SummaryStrip(summary) }
        }
        items(
            count = items.itemCount,
            key = items.itemKey {
                when (it) {
                    is HistoryItem.Header -> "day-${it.key}"
                    is HistoryItem.Row -> "trx-${it.row.id}"
                }
            },
            contentType = items.itemContentType { it::class.simpleName },
        ) { index ->
            when (val item = items[index]) {
                is HistoryItem.Header -> DayHeader(item.key, summary?.perHari?.get(item.key))
                is HistoryItem.Row -> TransactionRow(item.row, showCashier, onClick = { onOpen(item.row.id) })
                null -> Unit
            }
        }
        item(key = "append", contentType = "status") {
            PageStatus(items.loadState.append, items::retry)
        }
    }
}

/** ".sumstrip": dua kartu (1 : 1,4); "Total penjualan" berlatar hijau sage. */
@Composable
private fun SummaryStrip(summary: HistorySummary) {
    val colors = FavrTheme.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FavrDimens.tileSpacing)) {
        SummaryCell("Transaksi", summary.jumlahTransaksi.toString(), colors.card, colors.ink2, colors.ink, Modifier.weight(1f))
        SummaryCell(
            "Total penjualan", formatRupiah(summary.totalPenjualan), colors.sage, colors.onSage, colors.onAccent,
            Modifier.weight(1.4f),
        )
    }
}

@Composable
private fun SummaryCell(label: String, value: String, latar: Color, warnaLabel: Color, warnaNilai: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .then(
                // Sel putih jadi kaca; sel berwarna (total penjualan) tetap padat dengan tepi cahaya.
                if (latar == FavrTheme.colors.card) Modifier.kaca(RoundedCornerShape(20.dp))
                else Modifier.background(latar, RoundedCornerShape(20.dp)).tepiCahaya(RoundedCornerShape(20.dp)),
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = warnaLabel)
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.ExtraBold), color = warnaNilai)
    }
}

/** ".group-h": "Hari ini" di kiri, total hari itu di kanan. */
@Composable
private fun DayHeader(key: String, total: Double?) {
    val colors = FavrTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 2.dp, end = 2.dp, top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(dayLabel(key), style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink2)
        if (total != null) {
            Text(formatRupiah(total), style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = colors.ink3)
        }
    }
}

private data class MethodStyle(val label: String, val icon: ImageVector)

private fun methodStyle(metode: String): MethodStyle = when (metode) {
    "qris" -> MethodStyle("QRIS", FavrIcons.Qr)
    "transfer" -> MethodStyle("Transfer", FavrIcons.Card)
    else -> MethodStyle("Tunai", FavrIcons.Wallet)
}

/** Satu baris transaksi. Dipakai juga oleh Beranda kasir ("Transaksi terakhir Anda"). */
@Composable
fun TransactionRow(row: HistoryRow, showCashier: Boolean, onClick: () -> Unit) {
    val colors = FavrTheme.colors
    val method = methodStyle(row.metodeBayar)
    val (container, tint) = when (row.metodeBayar) {
        // METHOD_IC di prototype: Tunai sage, Transfer kabut, QRIS lime; ikonnya hitam.
        "qris" -> colors.accent to colors.onAccent
        "transfer" -> colors.mist to colors.onAccent
        else -> colors.sage to colors.onAccent
    }
    val meta = buildString {
        append(formatJam(row.waktu))
        append(" · ${formatQuantity(row.jumlahItem)} item")
        if (showCashier) append(" · ${row.kasir.nama.substringBefore(' ')}")
    }

    ListCard(onClick = onClick) {
        MethodIcon(method.icon, container, tint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(row.nomor, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(meta, style = MaterialTheme.typography.bodySmall, color = colors.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(formatRupiah(row.total), style = MaterialTheme.typography.titleMedium)
            Text(method.label, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
        }
    }
}

@Composable
private fun MethodIcon(icon: ImageVector, container: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(container, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun PageStatus(state: LoadState, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state is LoadState.Loading -> SkeletonRow(rememberSkeletonColor())
            state is LoadState.Error -> TextButton(onClick = onRetry) { Text("Gagal memuat. Coba lagi") }
            state.endOfPaginationReached -> Text(
                "Semua transaksi sudah ditampilkan",
                style = MaterialTheme.typography.bodySmall,
                color = FavrTheme.colors.ink3,
            )
        }
    }
}
