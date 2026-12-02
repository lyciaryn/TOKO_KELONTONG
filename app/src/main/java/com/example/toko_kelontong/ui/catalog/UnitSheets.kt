package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.ui.components.Banner
import com.example.toko_kelontong.ui.components.DangerButton
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SheetIconTone
import com.example.toko_kelontong.ui.components.SheetTitle
import com.example.toko_kelontong.ui.components.SwitchRow

@Composable
fun UnitSheetHost(
    state: UnitSheetState,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onAbbreviationChange: (String) -> Unit,
    onAllowDecimalChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
    val sheet = state.sheet ?: return
    LarisSheet(onDismiss = onDismiss) {
        when (sheet) {
            is UnitSheet.Editor -> UnitEditorContent(
                editor = sheet,
                busy = state.busy,
                onNameChange = onNameChange,
                onAbbreviationChange = onAbbreviationChange,
                onAllowDecimalChange = onAllowDecimalChange,
                onSave = onSave,
            )
            is UnitSheet.ConfirmDelete -> {
                SheetIcon(Icons.Outlined.Delete)
                SheetHeading("Hapus ${sheet.unit.nama}?", "Satuan ini tidak dipakai produk mana pun dan akan dihapus permanen.")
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
            is UnitSheet.InUse -> {
                SheetIcon(Icons.Outlined.ReportProblem, SheetIconTone.Lime)
                SheetHeading(
                    "${sheet.unit.nama} masih dipakai",
                    "Ada ${sheet.unit.jumlahProduk} produk yang memakai satuan ini. " +
                        "Pindahkan produk ke satuan lain dulu, lalu hapus satuannya.",
                )
                SheetActions { PrimaryButton("Mengerti", onDismiss, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun UnitEditorContent(
    editor: UnitSheet.Editor,
    busy: Boolean,
    onNameChange: (String) -> Unit,
    onAbbreviationChange: (String) -> Unit,
    onAllowDecimalChange: (Boolean) -> Unit,
    onSave: () -> Unit,
) {
    SheetTitle(if (editor.editing == null) "Satuan baru" else "Ubah satuan")
    editor.formError?.let { Banner(it, isError = true) }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LarisTextField(
            label = "Nama satuan",
            value = editor.name,
            onValueChange = onNameChange,
            error = editor.nameError,
            placeholder = "mis. Karung",
            enabled = !busy,
            modifier = Modifier.weight(1.4f),
        )
        LarisTextField(
            label = "Singkatan",
            value = editor.abbreviation,
            onValueChange = onAbbreviationChange,
            error = editor.abbreviationError,
            placeholder = "mis. krg",
            enabled = !busy,
            modifier = Modifier.weight(1f),
        )
    }
    SwitchRow(
        title = "Boleh desimal",
        subtitle = "Aktifkan untuk satuan timbang, mis. 1,5 kg",
        checked = editor.allowDecimal,
        onCheckedChange = onAllowDecimalChange,
        enabled = !busy,
    )
    PrimaryButton(
        text = if (busy) "Menyimpan..." else "Simpan satuan",
        onClick = onSave,
        enabled = !busy,
        leadingIcon = if (busy) null else Icons.Outlined.Check,
    )
}
