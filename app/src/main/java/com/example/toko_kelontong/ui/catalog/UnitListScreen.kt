package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.EntityRow
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListHeader
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun UnitListScreen(viewModel: UnitViewModel, canManage: Boolean, onBack: () -> Unit) {
    val state by viewModel.units.collectAsStateWithLifecycle()
    val sheetState by viewModel.sheetState.collectAsStateWithLifecycle()

    CollectFormEvents(viewModel.events)

    ScreenLayout(
        title = "Satuan",
        subtitle = "Kelola satuan untuk form produk",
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
    val colors = LarisTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        item(key = "head") {
            ListHeader("${units.size} satuan", "Satuan baru".takeIf { canManage }, onCreate)
        }
        items(units, key = { it.id }) { unit ->
            EntityRow(
                title = "${unit.nama} (${unit.singkatan})",
                subtitle = unitSummary(unit),
                icon = Icons.Outlined.Inventory2,
                tone = colors.mist,
                onEdit = { onEdit(unit) }.takeIf { canManage },
                onDelete = { onDelete(unit) }.takeIf { canManage },
            )
        }
    }
}

private fun unitSummary(unit: Satuan): String {
    val usage = if (unit.jumlahProduk == 0) "Belum dipakai" else "${unit.jumlahProduk} produk"
    return if (unit.bolehDesimal) "$usage · boleh desimal" else usage
}
