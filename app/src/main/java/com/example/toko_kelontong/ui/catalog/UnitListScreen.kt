package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun UnitListScreen(viewModel: UnitViewModel, canManage: Boolean, onBack: () -> Unit) {
    val state by viewModel.units.collectAsStateWithLifecycle()
    val sheetState by viewModel.sheetState.collectAsStateWithLifecycle()
    val count = (state as? UiState.Success)?.data?.size

    CollectFormEvents(viewModel.events)

    ScreenLayout(
        title = "Satuan",
        subtitle = count?.let { "$it satuan" },
        onBack = onBack,
    ) {
        when (val current = state) {
            UiState.Loading -> SkeletonList()
            UiState.Empty -> EmptyState(
                icon = Icons.Outlined.Straighten,
                title = "Belum ada satuan",
                message = "Satuan yang ditambahkan akan tampil di sini.",
            )
            is UiState.Error -> ErrorState(current.message, viewModel::load)
            is UiState.Success -> UnitLazyList(current.data, canManage, viewModel::openCreate, viewModel::openEdit, viewModel::openDelete)
        }
    }

    UnitSheetHost(
        state = sheetState,
        onDismiss = viewModel::dismissSheet,
        onNameChange = viewModel::onNameChange,
        onAbbreviationChange = viewModel::onAbbreviationChange,
        onAllowDecimalChange = viewModel::onAllowDecimalChange,
        onSave = viewModel::save,
        onConfirmDelete = viewModel::confirmDelete,
    )
}

@Composable
private fun UnitLazyList(
    units: List<Satuan>,
    canManage: Boolean,
    onCreate: () -> Unit,
    onEdit: (Satuan) -> Unit,
    onDelete: (Satuan) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        item(key = "head") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${units.size} satuan",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = LarisTheme.colors.ink2,
                )
                if (canManage) {
                    Button(
                        onClick = onCreate,
                        modifier = Modifier.height(40.dp),
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                    ) {
                        Icon(Icons.Outlined.Add, null, Modifier.size(18.dp), tint = LarisTheme.colors.accent)
                        Spacer(Modifier.width(6.dp))
                        Text("Satuan baru", style = MaterialTheme.typography.labelMedium, color = LarisTheme.colors.accent)
                    }
                }
            }
        }
        items(units, key = { it.id }) { UnitRow(it, canManage, onEdit, onDelete) }
    }
}

@Composable
private fun UnitRow(
    unit: Satuan,
    canManage: Boolean,
    onEdit: (Satuan) -> Unit,
    onDelete: (Satuan) -> Unit,
) {
    ListCard {
        Thumbnail(fallbackIcon = Icons.Outlined.Straighten, toneKey = unit.id, size = 42.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("${unit.nama} (${unit.singkatan})", style = MaterialTheme.typography.titleMedium)
            Text(
                unitSummary(unit),
                style = MaterialTheme.typography.bodySmall,
                color = LarisTheme.colors.ink3,
            )
        }
        if (canManage) {
            SquareIconButton(Icons.Outlined.Edit, "Ubah ${unit.nama}", { onEdit(unit) }, flat = true, size = 36.dp)
            SquareIconButton(Icons.Outlined.Delete, "Hapus ${unit.nama}", { onDelete(unit) }, flat = true, size = 36.dp)
        }
    }
}

private fun unitSummary(unit: Satuan): String {
    val usage = if (unit.jumlahProduk == 0) "Belum dipakai" else "${unit.jumlahProduk} produk"
    return if (unit.bolehDesimal) "$usage · boleh desimal" else usage
}
