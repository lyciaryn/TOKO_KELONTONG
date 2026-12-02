package com.example.toko_kelontong.ui.report

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.model.Dashboard
import com.example.toko_kelontong.data.model.ImportResult
import com.example.toko_kelontong.data.model.ReportSummary
import com.example.toko_kelontong.ui.catalog.ProductRow
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun DashboardScreen(
    session: Session,
    viewModel: DashboardViewModel,
    onOpenReport: () -> Unit,
    onOpenImport: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScreenLayout(title = "Halo, ${session.nama.orEmpty()}", subtitle = "Ringkasan hari ini") {
        when (val current = state) {
            UiState.Loading -> SkeletonList()
            UiState.Empty -> EmptyState(Icons.Outlined.Dashboard, "Belum ada data", "Ringkasan akan tampil di sini.")
            is UiState.Error -> ErrorState(current.message, viewModel::load)
            is UiState.Success -> DashboardContent(current.data, onOpenReport, onOpenImport)
        }
    }
}

@Composable
private fun DashboardContent(data: Dashboard, onOpenReport: () -> Unit, onOpenImport: () -> Unit) {
    ScreenScrollColumn {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Omzet", formatRupiah(data.omzet), Modifier.weight(1f))
            StatCard("Transaksi", data.jumlahTransaksi.toString(), Modifier.weight(1f))
        }
        StatCard("Laba kotor", formatRupiah(data.laba))
        PrimaryButton("Laporan penjualan", onOpenReport)
        PrimaryButton("Impor produk dari Excel/CSV", onOpenImport)

        Text("Stok menipis (${data.stokMenipis.size})", style = MaterialTheme.typography.titleMedium)
        if (data.stokMenipis.isEmpty()) {
            Text("Semua stok masih aman.", color = LarisTheme.colors.ink2)
        }
        data.stokMenipis.forEach { ProductRow(it, searchTerm = "") }
    }
}

@Composable
fun ReportScreen(viewModel: ReportViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val days by viewModel.days.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var format by remember { mutableStateOf("csv") }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        if (uri != null) {
            viewModel.export(format) { bytes ->
                val output = context.contentResolver.openOutputStream(uri)
                    ?: error("Tidak bisa menulis berkas")
                output.use { it.write(bytes) }
            }
        }
    }

    ScreenLayout(title = "Laporan penjualan", onBack = onBack) {
        ScreenScrollColumn {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7 to "7 hari", 30 to "30 hari").forEach { (value, label) ->
                    FilterChip(
                        selected = days == value,
                        onClick = { viewModel.selectDays(value) },
                        label = { Text(label) },
                    )
                }
            }
            when (val current = state) {
                UiState.Loading -> SkeletonList(rows = 3)
                UiState.Empty -> Text("Belum ada data.", color = LarisTheme.colors.ink2)
                is UiState.Error -> ErrorState(current.message, viewModel::load)
                is UiState.Success -> SummaryContent(current.data)
            }
            PrimaryButton("Ekspor CSV", { format = "csv"; saver.launch("laporan.csv") })
            PrimaryButton("Ekspor Excel", { format = "xlsx"; saver.launch("laporan.xlsx") })
            message?.let { Text(it, color = LarisTheme.colors.ink2) }
        }
    }
}

@Composable
private fun SummaryContent(data: ReportSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Omzet", formatRupiah(data.omzet), Modifier.weight(1f))
            StatCard("Transaksi", data.jumlahTransaksi.toString(), Modifier.weight(1f))
        }
        StatCard("Laba kotor", formatRupiah(data.laba))

        Text("Metode bayar", style = MaterialTheme.typography.titleMedium)
        data.perMetode.forEach {
            ListCard {
                Text(it.metode.replaceFirstChar(Char::uppercase), Modifier.weight(1f))
                Text("${it.jumlah}x · ${formatRupiah(it.total)}")
            }
        }

        Text("Produk terlaris", style = MaterialTheme.typography.titleMedium)
        if (data.produkTerlaris.isEmpty()) Text("Belum ada penjualan.", color = LarisTheme.colors.ink2)
        data.produkTerlaris.forEach {
            ListCard {
                Text(it.nama, Modifier.weight(1f))
                Text("${formatQuantity(it.qty)} terjual")
            }
        }
    }
}

@Composable
fun ImportScreen(viewModel: ImportViewModel, onBack: () -> Unit) {
    ScreenLayout(title = "Impor produk", onBack = onBack) {
        ImportContent(viewModel)
    }
}

@Composable
fun ImportContent(viewModel: ImportViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.readFile(uri) }
                .onSuccess { (name, bytes) -> viewModel.import(name, bytes) }
                .onFailure { viewModel.fail("Berkas tidak dapat dibaca.") }
        }
    }

    ScreenScrollColumn {
        ImportFormatCard()
        PrimaryButton(
            text = if (state.loading) "Mengimpor..." else "Pilih berkas Excel atau CSV",
            onClick = { picker.launch(arrayOf("*/*")) },
            enabled = !state.loading,
            leadingIcon = if (state.loading) null else Icons.Outlined.FileUpload,
        )
        state.error?.let { Banner(it, isError = true) }
        state.result?.let { ImportResultSection(it) }
    }
}

@Composable
private fun ImportFormatCard() {
    val colors = LarisTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth().softShadow(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = colors.card,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Format kolom", style = MaterialTheme.typography.titleMedium)
            ColumnGroup("Wajib", IMPORT_REQUIRED_COLUMNS)
            ColumnGroup("Opsional", IMPORT_OPTIONAL_COLUMNS)
            Text(
                "Baris pertama adalah nama kolom. Kategori dan satuan yang belum ada akan ditolak, " +
                    "tambahkan dulu di Kategori & data.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink3,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnGroup(title: String, columns: List<String>) {
    val colors = LarisTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = colors.ink2)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            columns.forEach {
                Surface(shape = MaterialTheme.shapes.small, color = colors.track) {
                    Text(
                        it,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportResultSection(result: ImportResult) {
    Banner("${result.berhasil} baris berhasil, ${result.gagal} gagal", isError = result.gagal > 0)
    result.barisGagal.forEach {
        ListCard {
            Text("Baris ${it.baris}", style = MaterialTheme.typography.titleMedium)
            Text(it.alasan, Modifier.weight(1f), color = LarisTheme.colors.danger)
        }
    }
}

private val IMPORT_REQUIRED_COLUMNS = listOf("nama_produk", "kategori", "satuan", "harga_beli", "harga_jual")
private val IMPORT_OPTIONAL_COLUMNS = listOf("stok", "stok_minimum", "barcode", "tgl_kedaluwarsa")

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    ListCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = LarisTheme.colors.ink3)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

private fun Context.readFile(uri: Uri): Pair<String, ByteArray> {
    val name = contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
    } ?: "produk.csv"
    val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Berkas kosong")
    return name to bytes
}
