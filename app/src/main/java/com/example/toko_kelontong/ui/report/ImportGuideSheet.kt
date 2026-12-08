package com.example.toko_kelontong.ui.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

private data class GuideColumn(val name: String, val required: Boolean, val rule: String, val example: String)

private val GUIDE_COLUMNS = listOf(
    GuideColumn("nama", true, "Nama produk. Tidak boleh sama dengan produk yang sudah ada.", "Gula Pasir 1 kg"),
    GuideColumn("kategori", true, "Harus sama persis dengan kategori yang sudah ada (lihat lembar Kategori).", "Sembako"),
    GuideColumn(
        "harga_beli", true,
        "Harga beli per satuan. Angka saja, tanpa Rp atau titik. Boleh dikosongkan kalau harga_beli_kemasan dan isi_kemasan diisi.",
        "15500",
    ),
    GuideColumn("harga_jual", true, "Angka saja, tidak boleh lebih kecil dari harga_beli.", "17500"),
    GuideColumn("stok", true, "Bilangan bulat, 0 atau lebih.", "24"),
    GuideColumn("satuan", true, "Harus terdaftar di Pengaturan › Satuan (lihat lembar Satuan).", "kg"),
    GuideColumn("barcode", false, "8 sampai 13 digit angka, tidak boleh dipakai produk lain.", "8992761100036"),
    GuideColumn("stok_minimum", false, "Batas alert stok menipis. Kosong = memakai stok minimum bawaan toko.", "5"),
    GuideColumn(
        "harga_beli_kemasan", false,
        "Harga beli satu kemasan (dus, renteng, slop). Dipakai bila harga_beli kosong: harga_beli = harga_beli_kemasan ÷ isi_kemasan, dibulatkan.",
        "63000",
    ),
    GuideColumn("isi_kemasan", false, "Jumlah satuan dalam satu kemasan. Wajib diisi bila harga_beli_kemasan diisi.", "24"),
    GuideColumn("tgl_kedaluwarsa", false, "Format TTTT-BB-HH atau HH/BB/TTTT, tidak boleh sudah lewat.", "2027-06-30"),
)

@Composable
fun ImportGuideSheet(guide: ImportGuide, onDismiss: () -> Unit, onDownload: () -> Unit) {
    val colors = LarisTheme.colors
    LarisSheet(onDismiss = onDismiss) {
        SheetHeading(
            "Panduan kolom impor",
            "Urutan kolom bebas, yang penting nama kolom di baris pertama sama persis.",
        )
        val shape = RoundedCornerShape(20.dp)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .softShadow(shape),
            shape = shape,
            color = colors.card,
            contentColor = colors.ink,
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                GUIDE_COLUMNS.forEachIndexed { index, column ->
                    if (index > 0) HorizontalDivider(color = colors.line)
                    GuideRow(column)
                }
            }
        }
        if (guide.isLoading) {
            SkeletonBlock(rememberSkeletonColor(), Modifier.fillMaxWidth().height(62.dp))
        } else if (guide.categories.isNotEmpty() || guide.units.isNotEmpty()) {
            MistNote(
                buildAnnotatedString {
                    val strong = SpanStyle(color = colors.onAccent, fontWeight = FontWeight.ExtraBold)
                    append("Kategori saat ini: ")
                    withStyle(strong) { append(guide.categories.joinToString(", ")) }
                    append(". Satuan: ")
                    withStyle(strong) { append(guide.units.joinToString(", ")) }
                    append(".")
                },
            )
        }
        SheetActions {
            GhostButton("Tutup", onDismiss, Modifier.weight(1f))
            PrimaryButton("Template", onDownload, Modifier.weight(1f), leadingIcon = LarisIcons.Download)
        }
    }
}

@Composable
private fun GuideRow(column: GuideColumn) {
    val colors = LarisTheme.colors
    Column(Modifier.padding(vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ColumnToken(column.name, column.required)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (column.required) colors.primary else colors.mist,
                contentColor = if (column.required) colors.primaryIcon else colors.onMist,
            ) {
                Text(
                    if (column.required) "Wajib" else "Opsional",
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                )
            }
        }
        Text(column.rule, style = MaterialTheme.typography.bodySmall, color = colors.ink2)
        Text(
            "Contoh: ${column.example}",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = colors.ink3,
        )
    }
}
