package com.example.toko_kelontong.ui.catalog

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
    onShowProducts: (Int) -> Unit,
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
                SheetActions {
                    GhostButton("Tutup", onDismiss, Modifier.weight(1f))
                    PrimaryButton(
                        text = "Lihat produk",
                        onClick = {
                            onDismiss()
                            onShowProducts(sheet.category.id)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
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

@Composable
private fun ColorSwatches(selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.padding(vertical = 5.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CategoryPalette.forEach { hex ->
            val color = parseHexColor(hex) ?: return@forEach
            ColorSwatch(color, hex == selected) { onSelect(hex) }
        }
    }
}

@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val scale by animateFloatAsState(if (selected) 1.05f else 1f, tween(200), label = "swatch")
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(36.dp)
            .scale(scale)
            .drawBehind {
                if (selected) {
                    ring(colors.ink, 4.5.dp.toPx(), 12.dp.toPx())
                    ring(colors.paper, 2.5.dp.toPx(), 12.dp.toPx())
                }
            }
            .clip(shape)
            .background(color)
            .border(1.dp, Color(0x0F212121), shape)
            .semantics { this.selected = selected }
            .clickable(role = Role.RadioButton, onClick = onClick),
    )
}

private fun DrawScope.ring(color: Color, spread: Float, radius: Float) = drawRoundRect(
    color = color,
    topLeft = Offset(-spread, -spread),
    size = Size(size.width + spread * 2, size.height + spread * 2),
    cornerRadius = CornerRadius(radius + spread, radius + spread),
)
