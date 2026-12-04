package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Category
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.parseHexColor
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.EntityRow
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListHeader
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun CategoryListContent(viewModel: CategoryViewModel, canManage: Boolean, onShowProducts: (Int) -> Unit) {
    val state by viewModel.categories.collectAsStateWithLifecycle()
    val sheetState by viewModel.sheetState.collectAsStateWithLifecycle()

    CollectFormEvents(viewModel.events)

    when (val current = state) {
        UiState.Loading -> SkeletonList()
        UiState.Empty -> EmptyState(
            icon = Icons.Outlined.Category,
            title = "Belum ada kategori",
            message = "Kategori yang ditambahkan akan tampil di sini.",
        )
        is UiState.Error -> ErrorState(current.message, viewModel::load)
        is UiState.Success -> CategoryLazyList(
            categories = current.data.data,
            canManage = canManage,
            onCreate = viewModel::openCreate,
            onEdit = viewModel::openEdit,
            onDelete = viewModel::openDelete,
        )
    }

    CategorySheetHost(
        state = sheetState,
        onDismiss = viewModel::dismissSheet,
        onNameChange = viewModel::onNameChange,
        onColorChange = viewModel::onColorChange,
        onSave = viewModel::save,
        onConfirmDelete = viewModel::confirmDelete,
        onShowProducts = onShowProducts,
    )
}

@Composable
private fun CategoryLazyList(
    categories: List<Category>,
    canManage: Boolean,
    onCreate: () -> Unit,
    onEdit: (Category) -> Unit,
    onDelete: (Category) -> Unit,
) {
    val tones = LarisTheme.colors.tones
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        item(key = "head") {
            ListHeader("${categories.size} kategori", "Kategori baru".takeIf { canManage }, onCreate)
        }
        items(categories, key = { it.id }) { category ->
            EntityRow(
                title = category.nama,
                subtitle = if (category.jumlahProduk == 0) "Belum ada produk" else "${category.jumlahProduk} produk",
                icon = Icons.Outlined.Sell,
                tone = parseHexColor(category.warna) ?: tones[category.id.mod(tones.size)],
                onEdit = { onEdit(category) }.takeIf { canManage },
                onDelete = { onDelete(category) }.takeIf { canManage },
            )
        }
    }
}
