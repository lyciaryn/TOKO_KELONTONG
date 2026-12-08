package com.example.toko_kelontong.ui.report

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.ImportResult
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.mimeTypeOf
import com.example.toko_kelontong.ui.common.saveToDownloads
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.JenisToast
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SmallButtonStyle
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme

private val REQUIRED_COLUMNS = listOf("nama", "kategori", "harga_beli", "harga_jual", "stok", "satuan")
private val OPTIONAL_COLUMNS = listOf("barcode", "stok_minimum", "harga_beli_kemasan", "isi_kemasan", "tgl_kedaluwarsa")
private val SPREADSHEET_TYPES = arrayOf(
    "text/csv",
    "text/comma-separated-values",
    "application/vnd.ms-excel",
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
)

@Composable
fun ImportContent(viewModel: ImportViewModel, onShowProducts: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.import { context.readImportFile(uri) }
    }
    val downloadTemplate = { format: String ->
        viewModel.downloadTemplate(format) { name, bytes ->
            context.saveToDownloads(name, mimeTypeOf(format), bytes)
        }
    }

    CollectFormEvents(viewModel.events)

    when (val stage = state.stage) {
        ImportStage.Idle -> IdleContent(
            onDownload = downloadTemplate,
            onOpenGuide = viewModel::openGuide,
            onPickFile = { picker.launch(SPREADSHEET_TYPES) },
        )
        is ImportStage.Uploading -> UploadingContent(stage)
        is ImportStage.Done -> DoneContent(stage, viewModel::reset, onShowProducts)
    }

    state.guide?.let { guide ->
        ImportGuideSheet(
            guide = guide,
            onDismiss = viewModel::closeGuide,
            onDownload = {
                viewModel.closeGuide()
                downloadTemplate("xlsx")
            },
        )
    }
}

@Composable
private fun IdleContent(
    onDownload: (String) -> Unit,
    onOpenGuide: () -> Unit,
    onPickFile: () -> Unit,
) {
    ScreenScrollColumn {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            TemplateCard(onDownload)
            ColumnFormatCard(onOpenGuide)
            DropZone(onPickFile)
            MistNote(
                AnnotatedString(
                    "Setiap baris divalidasi di server. Baris yang salah tidak ikut disimpan dan " +
                        "muncul di laporan beserta alasannya.",
                ),
            )
        }
    }
}

@Composable
private fun TemplateCard(onDownload: (String) -> Unit) {
    val colors = LarisTheme.colors
    ReportCard(color = colors.accent, elevated = false) {
        CardHeader(
            title = "Template impor produk",
            subtitle = "Isi template ini di Excel, lalu unggah di bawah.",
            titleColor = colors.onAccent,
            subtitleColor = colors.onLime,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(colors.onAccent, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(LarisIcons.File, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmallButton(
                text = "Unduh CSV",
                onClick = { onDownload("csv") },
                modifier = Modifier.weight(1f),
                style = SmallButtonStyle.Translucent,
                icon = LarisIcons.Download,
            )
            SmallButton(
                text = "Unduh Excel",
                onClick = { onDownload("xlsx") },
                modifier = Modifier.weight(1f),
                style = SmallButtonStyle.Ink,
                icon = LarisIcons.Download,
            )
        }
        Text(
            buildAnnotatedString {
                val strong = SpanStyle(color = colors.onAccent, fontWeight = FontWeight.ExtraBold)
                append("Template Excel berisi lembar ")
                withStyle(strong) { append("Produk") }
                append(" (3 contoh baris), ")
                withStyle(strong) { append("Panduan") }
                append(" kolom, serta daftar ")
                withStyle(strong) { append("Kategori") }
                append(" dan ")
                withStyle(strong) { append("Satuan") }
                append(" yang berlaku di toko ini.")
            },
            modifier = Modifier.padding(top = 10.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = colors.onLime,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnFormatCard(onOpenGuide: () -> Unit) {
    ReportCard {
        CardHeader("Format kolom", "Baris pertama berisi nama kolom. Kolom hitam wajib diisi.") {
            SmallButton("Panduan", onOpenGuide, style = SmallButtonStyle.Outline, icon = LarisIcons.Info)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            REQUIRED_COLUMNS.forEach { ColumnToken(it, required = true) }
            OPTIONAL_COLUMNS.forEach { ColumnToken(it, required = false) }
        }
        Text(
            buildAnnotatedString {
                append("Beli per dus atau renteng? Kosongkan ")
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("harga_beli") }
                append(" lalu isi ")
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("harga_beli_kemasan") }
                append(" dan ")
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("isi_kemasan") }
                append(". Harga beli per satuan dihitung otomatis.")
            },
            style = MaterialTheme.typography.bodySmall,
            color = LarisTheme.colors.ink3,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
fun ColumnToken(name: String, required: Boolean) {
    val colors = LarisTheme.colors
    Text(
        name,
        modifier = Modifier
            .background(if (required) colors.ink else colors.paper, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        color = if (required) colors.paper else colors.ink2,
    )
}

@Composable
private fun DropZone(onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.dropFill)
            .drawBehind {
                val stroke = 2.dp.toPx()
                drawRoundRect(
                    color = colors.dropBorder,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(22.dp.toPx()),
                    style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .padding(bottom = 4.dp)
                .size(52.dp)
                .background(colors.accent, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(LarisIcons.Upload, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(24.dp))
        }
        Text(
            "Pilih file Excel atau CSV",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
        )
        Text(
            ".xlsx, .xls, atau .csv · maksimal 5 MB",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = colors.ink3,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun MistNote(text: AnnotatedString) {
    val colors = LarisTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.mist, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(LarisIcons.Info, contentDescription = null, tint = colors.onMist, modifier = Modifier.size(18.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp, lineHeight = 19.sp),
            color = colors.onMist,
        )
    }
}

@Composable
private fun UploadingContent(stage: ImportStage.Uploading) {
    val colors = LarisTheme.colors
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.padding(horizontal = LarisDimens.screenPadding)) {
            FileChip(
                icon = LarisIcons.File,
                title = stage.fileName,
                subtitle = "Mengunggah dan memvalidasi ${stage.rows?.let { "$it baris" } ?: "file"}…",
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp)
                        .height(6.dp),
                    color = colors.ink,
                    trackColor = colors.track,
                )
            }
        }
        SkeletonList(rows = 3)
    }
}

@Composable
private fun DoneContent(stage: ImportStage.Done, onReset: () -> Unit, onShowProducts: () -> Unit) {
    val result = stage.result
    ScreenScrollColumn {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FileChip(LarisIcons.Check, stage.fileName, "${result.berhasil + result.gagal} baris diproses")
            ResultCounters(result)
            if (result.barisGagal.isNotEmpty()) FailedRowsCard(result)
            if (result.produkBaru.isNotEmpty()) NewProductsCard(result)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton("Impor lagi", onReset, Modifier.weight(1f))
                PrimaryButton("Lihat produk", onShowProducts, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ResultCounters(result: ImportResult) {
    val colors = LarisTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Counter(result.berhasil, "baris berhasil diimpor", colors.sage, colors.onSage, colors.onAccent, Modifier.weight(1f))
        Counter(result.gagal, "baris gagal", colors.dangerSoft, colors.danger, colors.ink, Modifier.weight(1f))
    }
}

@Composable
private fun Counter(
    value: Int,
    label: String,
    background: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .background(background, RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        Text(
            value.toString(),
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp, lineHeight = 36.sp),
            color = valueColor,
        )
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp), color = labelColor)
    }
}

@Composable
private fun FailedRowsCard(result: ImportResult) {
    val colors = LarisTheme.colors
    val context = LocalContext.current
    val toast = LocalToast.current
    ReportCard {
        CardHeader("Laporan baris gagal", "Perbaiki di Excel lalu impor ulang baris ini saja.") {
            SmallButton(
                text = "Salin",
                onClick = {
                    val report = result.barisGagal.joinToString("\n") { "Baris ${it.baris}\t${it.nama}\t${it.alasan}" }
                    context.copyToClipboard(report)
                    toast.tampilkan("Laporan baris gagal disalin", JenisToast.Info)
                },
                style = SmallButtonStyle.Outline,
                icon = LarisIcons.Copy,
            )
        }
        result.barisGagal.forEach { row ->
            Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.size(width = 62.dp, height = 24.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = colors.dangerSoft,
                    contentColor = colors.danger,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Baris ${row.baris}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(row.nama.ifBlank { "(tanpa nama)" }, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                    Text(row.alasan, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp), color = colors.ink2)
                }
            }
        }
    }
}

@Composable
private fun NewProductsCard(result: ImportResult) {
    ReportCard {
        CardHeader("Produk baru")
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            result.produkBaru.forEach { product ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        buildAnnotatedString {
                            append(product.nama)
                            if (product.dariKemasan) {
                                withStyle(SpanStyle(color = LarisTheme.colors.ink3, fontSize = 12.sp)) {
                                    append(" · beli ${formatRupiah(product.hargaBeli)} dari kemasan")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = LarisTheme.colors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(formatRupiah(product.hargaJual), style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp))
                }
            }
        }
    }
}

fun Context.copyToClipboard(text: String) {
    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Laris", text))
}

private fun Context.readImportFile(uri: Uri): ImportFile {
    val name = contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
    } ?: "produk.csv"
    val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Berkas kosong")
    return ImportFile(name, bytes)
}
