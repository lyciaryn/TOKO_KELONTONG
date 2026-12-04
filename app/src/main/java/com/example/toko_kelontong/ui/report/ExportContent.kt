package com.example.toko_kelontong.ui.report

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.ReportSummary
import com.example.toko_kelontong.data.model.ReportTransaction
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.mimeTypeOf
import com.example.toko_kelontong.ui.common.saveToDownloads
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.FieldFrame
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTabs
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SheetIconTone
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.LarisTheme
import java.util.Locale

private const val PREVIEW_ROWS = 4
private val COLUMN_WEIGHTS = listOf(1.55f, 1.15f, 0.85f, 1.05f)

@Composable
fun ExportContent(viewModel: ExportViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    val summary = (state.summary as? UiState.Success)?.data

    CollectFormEvents(viewModel.events)

    ScreenScrollColumn {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FieldFrame("Periode laporan") {
                LarisTabs(
                    options = ExportPeriod.entries,
                    selected = state.period,
                    label = { it.label },
                    onSelect = viewModel::onPeriodChange,
                )
            }
            FieldFrame("Format file") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExportFormat.entries.forEach { format ->
                        FormatOption(
                            format = format,
                            selected = format == state.format,
                            onClick = { viewModel.onFormatChange(format) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            when (val current = state.summary) {
                UiState.Loading -> PreviewSkeleton()
                UiState.Empty -> Unit
                is UiState.Error -> ErrorState(current.message, viewModel::loadSummary)
                is UiState.Success -> PreviewCard(state.period, current.data)
            }
            PrimaryButton(
                text = if (state.exporting) "Menyiapkan..." else "Ekspor ${state.format.label}",
                onClick = {
                    val extension = state.format.extension
                    viewModel.export { name, bytes ->
                        context.saveToDownloads(name, mimeTypeOf(extension), bytes)
                    }
                },
                enabled = !state.exporting && (summary?.jumlahTransaksi ?: 0) > 0,
                leadingIcon = Icons.Outlined.FileDownload,
            )
        }
    }

    state.exported?.let { report ->
        ExportedSheet(
            report = report,
            onCopy = { viewModel.copyCsv { csv -> context.copyToClipboard(csv) } },
            onDismiss = viewModel::dismissExported,
        )
    }
}

@Composable
private fun FormatOption(format: ExportFormat, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = colors.card,
        contentColor = colors.ink,
        border = BorderStroke(if (selected) 2.dp else 1.5.dp, if (selected) colors.ink else colors.line),
    ) {
        Row(
            Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .background(if (format == ExportFormat.Excel) colors.sage else colors.mist, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    format.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = colors.onAccent,
                )
            }
            Column {
                Text(format.label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                Text(format.description, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp), color = colors.ink3)
            }
        }
    }
}

@Composable
private fun PreviewCard(period: ExportPeriod, summary: ReportSummary) {
    val colors = LarisTheme.colors
    ReportCard {
        CardHeader("Pratinjau laporan", "${period.label} · ${summary.jumlahTransaksi} transaksi")
        Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Total("Omzet", formatRupiah(summary.omzet), Modifier.weight(1f))
            Total("Laba kotor", formatRupiah(summary.laba), Modifier.weight(1f))
        }
        TableRow(listOf("NO. TRANSAKSI", "TANGGAL", "KASIR", "TOTAL"), header = true)
        HorizontalDivider(thickness = 1.5.dp, color = colors.line)
        val rows = summary.transaksi.take(PREVIEW_ROWS)
        if (rows.isEmpty()) {
            Text("Tidak ada transaksi", Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
        }
        rows.forEach {
            TableRow(it.cells())
            HorizontalDivider(color = colors.line)
        }
        val remaining = summary.jumlahTransaksi - rows.size
        if (rows.isNotEmpty() && remaining > 0) {
            Text(
                "+ $remaining baris lainnya di file",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                color = colors.ink3,
            )
        }
    }
}

@Composable
private fun PreviewSkeleton() {
    val color = rememberSkeletonColor()
    ReportCard {
        Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonBlock(color, Modifier.fillMaxWidth(0.52f).height(18.dp))
            SkeletonBlock(color, Modifier.fillMaxWidth(0.38f).height(11.dp))
        }
        Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(2) { SkeletonBlock(color, Modifier.weight(1f).height(62.dp)) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(PREVIEW_ROWS + 1) { SkeletonBlock(color, Modifier.fillMaxWidth().height(14.dp)) }
        }
    }
}

@Composable
private fun Total(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Column(
        modifier
            .background(colors.paper, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = colors.ink3)
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp))
    }
}

@Composable
private fun TableRow(cells: List<String>, header: Boolean = false) {
    val colors = LarisTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = if (header) 6.dp else 8.dp),
    ) {
        cells.forEachIndexed { index, cell ->
            Text(
                cell,
                modifier = Modifier
                    .weight(COLUMN_WEIGHTS[index])
                    .padding(horizontal = 3.dp),
                style = if (header) {
                    MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp)
                } else {
                    MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp)
                },
                color = if (header) colors.ink3 else Color.Unspecified,
                textAlign = if (index == cells.lastIndex) TextAlign.End else TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun ReportTransaction.cells(): List<String> {
    val date = waktu.substringBefore(' ').split('-')
    val time = waktu.substringAfter(' ').replace(':', '.')
    val shortDate = if (date.size == 3) "${date[2]}/${date[1]} $time" else waktu
    return listOf(nomor, shortDate, kasir.substringBefore(' '), formatRupiah(total))
}

@Composable
private fun ExportedSheet(report: ExportedReport, onCopy: () -> Unit, onDismiss: () -> Unit) {
    val colors = LarisTheme.colors
    val size = String.format(Locale.US, "%.1f", report.sizeBytes / 1024.0).replace('.', ',')
    LarisSheet(onDismiss = onDismiss) {
        SheetIcon(Icons.Outlined.Check, SheetIconTone.Sage)
        SheetHeading("Laporan siap", "File disimpan di ${report.location}.")
        FileChip(
            icon = Icons.Outlined.Description,
            title = report.name,
            subtitle = "$size KB · ${report.transactions} transaksi",
            iconColor = if (report.format == ExportFormat.Excel) colors.sage else colors.mist,
        )
        SheetActions {
            GhostButton("Salin CSV", onCopy, Modifier.weight(1f), leadingIcon = Icons.Outlined.ContentCopy)
            PrimaryButton("Selesai", onDismiss, Modifier.weight(1f))
        }
    }
}
