package com.example.toko_kelontong.ui.report

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.ReportSummary
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.FieldFrame
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

@Composable
fun ExportContent(viewModel: ExportViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        if (uri != null) {
            viewModel.export { bytes ->
                val output = context.contentResolver.openOutputStream(uri) ?: error("Tidak bisa menulis berkas")
                output.use { it.write(bytes) }
            }
        }
    }

    CollectFormEvents(viewModel.events)

    ScreenScrollColumn {
        FieldFrame("Periode") {
            SegmentedControl(
                options = ExportPeriod.entries.map { SegmentOption(it, it.label, it.icon()) },
                selected = state.period,
                onSelect = viewModel::onPeriodChange,
            )
        }
        FieldFrame("Format berkas") {
            SegmentedControl(
                options = ExportFormat.entries.map { SegmentOption(it, it.label, it.icon()) },
                selected = state.format,
                onSelect = viewModel::onFormatChange,
            )
        }
        when (val summary = state.summary) {
            UiState.Loading -> SkeletonList(rows = 2)
            UiState.Empty -> Unit
            is UiState.Error -> ErrorState(summary.message, viewModel::loadSummary)
            is UiState.Success -> SummaryPreview(summary.data)
        }
        PrimaryButton(
            text = if (state.exporting) "Menyiapkan..." else "Simpan laporan",
            onClick = { saver.launch(viewModel.fileName()) },
            enabled = !state.exporting,
            leadingIcon = if (state.exporting) null else Icons.Outlined.FileDownload,
        )
    }
}

@Composable
private fun SummaryPreview(summary: ReportSummary) {
    val colors = LarisTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth().softShadow(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = colors.card,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Yang akan diekspor", style = MaterialTheme.typography.titleMedium)
            PreviewRow("Transaksi", summary.jumlahTransaksi.toString())
            PreviewRow("Omzet", formatRupiah(summary.omzet))
            PreviewRow("Laba kotor", formatRupiah(summary.laba))
        }
    }
}

@Composable
private fun PreviewRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LarisTheme.colors.ink2)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

private fun ExportPeriod.icon() = when (this) {
    ExportPeriod.Today -> Icons.Outlined.Today
    ExportPeriod.Week -> Icons.Outlined.DateRange
    ExportPeriod.Month -> Icons.Outlined.CalendarMonth
}

private fun ExportFormat.icon() = when (this) {
    ExportFormat.Excel -> Icons.Outlined.TableChart
    ExportFormat.Csv -> Icons.Outlined.Description
}
