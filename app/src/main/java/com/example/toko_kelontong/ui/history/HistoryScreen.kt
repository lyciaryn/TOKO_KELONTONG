package com.example.toko_kelontong.ui.history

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Today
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.toko_kelontong.ui.components.SearchField
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SkeletonRow
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

private val rangeOptions = listOf(
    SegmentOption(HistoryRange.TODAY, HistoryRange.TODAY.label, Icons.Outlined.Today),
    SegmentOption(HistoryRange.WEEK, HistoryRange.WEEK.label, Icons.Outlined.DateRange),
    SegmentOption(HistoryRange.MONTH, HistoryRange.MONTH.label, Icons.Outlined.CalendarMonth),
)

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

    ScreenLayout(
        title = "Riwayat",
        subtitle = if (isPemilik) "Semua transaksi toko" else "Hanya transaksi yang Anda catat",
        actions = {
            if (isPemilik) SquareIconButton(Icons.Outlined.FileDownload, "Ekspor laporan", onExport)
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = LarisDimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
        ) {
            SegmentedControl(rangeOptions, filter.range, viewModel::onRangeChange)
            SearchField(
                value = filter.search,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Cari nomor transaksi",
            )
        }
        HistoryResults(
            items = items,
            filter = filter,
            summary = summary,
            showCashier = isPemilik,
            onOpen = onOpen,
            modifier = Modifier
                .weight(1f)
                .padding(top = LarisDimens.itemSpacing),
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
            icon = Icons.Outlined.SearchOff,
            title = "Nomor tidak ditemukan",
            message = "Tidak ada transaksi dengan nomor “$search” di periode ini.",
        )
    } else {
        EmptyState(
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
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
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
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
                is HistoryItem.Header -> DayHeader(item.key)
                is HistoryItem.Row -> TransactionRow(item.row, showCashier, onClick = { onOpen(item.row.id) })
                null -> Unit
            }
        }
        item(key = "append", contentType = "status") {
            PageStatus(items.loadState.append, items::retry)
        }
    }
}

@Composable
private fun SummaryStrip(summary: HistorySummary) {
    val colors = LarisTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card, MaterialTheme.shapes.large)
            .padding(16.dp),
    ) {
        SummaryCell("Transaksi", summary.jumlahTransaksi.toString(), Modifier.weight(1f))
        SummaryCell("Total penjualan", formatRupiah(summary.totalPenjualan), Modifier.weight(1f))
    }
}

@Composable
private fun SummaryCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = LarisTheme.colors.ink3)
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun DayHeader(key: String) {
    Text(
        dayLabel(key),
        style = MaterialTheme.typography.titleSmall,
        color = LarisTheme.colors.ink2,
        modifier = Modifier.padding(start = 2.dp, top = 8.dp),
    )
}

private data class MethodStyle(val label: String, val icon: ImageVector)

private fun methodStyle(metode: String): MethodStyle = when (metode) {
    "qris" -> MethodStyle("QRIS", Icons.Outlined.QrCode)
    "transfer" -> MethodStyle("Transfer", Icons.Outlined.AccountBalance)
    else -> MethodStyle("Tunai", Icons.Outlined.Payments)
}

/** Satu baris transaksi. Dipakai juga oleh Beranda kasir ("Transaksi terakhir Anda"). */
@Composable
fun TransactionRow(row: HistoryRow, showCashier: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val method = methodStyle(row.metodeBayar)
    val (container, tint) = when (row.metodeBayar) {
        "qris" -> colors.mist to colors.onMist
        "transfer" -> colors.accent to colors.onLime
        else -> colors.sage to colors.onSage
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
                color = LarisTheme.colors.ink3,
            )
        }
    }
}
