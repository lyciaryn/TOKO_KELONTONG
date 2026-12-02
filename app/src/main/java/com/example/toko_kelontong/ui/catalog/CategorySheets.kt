package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.common.parseHexColor
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.DangerButton
import com.example.toko_kelontong.ui.components.FieldFrame
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SheetIconTone
import com.example.toko_kelontong.ui.components.SheetTitle
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun CategorySheetHost(
    state: CategorySheetState,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onSave: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    val sheet = state.sheet ?: return
    LarisSheet(onDismiss = onDismiss) {
        when (sheet) {
            is CategorySheet.Editor -> EditorContent(sheet, state.busy, onNameChange, onColorChange, onSave)
            is CategorySheet.ConfirmDelete -> {
                SheetIcon(Icons.Outlined.Delete)
                SheetHeading(
                    "Hapus ${sheet.category.nama}?",
                    "Kategori ini kosong dan akan dihapus permanen.",
                )
                SheetActions {
                    GhostButton("Batal", onDismiss, Modifier.weight(1f), enabled = !state.busy)
                    DangerButton(
                        text = if (state.busy) "Menghapus..." else "Hapus",
                        onClick = onConfirmDelete,
                        modifier = Modifier.weight(1f),
                        enabled = !state.busy,
                    )
                }
            }
            is CategorySheet.InUse -> {
                SheetIcon(Icons.Outlined.ReportProblem, SheetIconTone.Lime)
                SheetHeading(
                    "${sheet.category.nama} masih dipakai",
                    "Ada ${sheet.category.jumlahProduk} produk di kategori ini. " +
                        "Pindahkan produk ke kategori lain dulu, lalu hapus kategorinya.",
                )
                SheetActions { PrimaryButton("Mengerti", onDismiss, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun EditorContent(
    editor: CategorySheet.Editor,
    busy: Boolean,
    onNameChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    SheetTitle(if (editor.editing == null) "Kategori baru" else "Ubah kategori")
    editor.formError?.let { Banner(it, isError = true) }
    LarisTextField(
        label = "Nama kategori",
        value = editor.name,
        onValueChange = onNameChange,
        error = editor.nameError,
        placeholder = "mis. Frozen Food",
        enabled = !busy,
    )
    FieldFrame("Warna penanda") {
        ColorSwatches(selected = editor.color, onSelect = onColorChange)
    }
    PrimaryButton(
        text = if (busy) "Menyimpan..." else "Simpan kategori",
        onClick = onSave,
        enabled = !busy,
        leadingIcon = if (busy) null else Icons.Outlined.Check,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatches(selected: String, onSelect: (String) -> Unit) {
    val colors = LarisTheme.colors
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CategoryPalette.forEach { hex ->
            val color = parseHexColor(hex) ?: return@forEach
            val isSelected = hex == selected
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color)
                    .drawBehind {
                        if (isSelected) {
                            drawCircle(colors.ink, radius = size.minDimension / 2 - 1.5.dp.toPx(), style = Stroke(3.dp.toPx()))
                        }
                    }
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) Icon(Icons.Outlined.Check, contentDescription = "Terpilih", tint = colors.ink, modifier = Modifier.size(18.dp))
            }
        }
    }
}
