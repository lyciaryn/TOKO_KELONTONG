package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Sell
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
import com.example.toko_kelontong.data.model.Category
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.parseHexColor
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun CategoryListContent(viewModel: CategoryViewModel, canManage: Boolean, onOpenUnits: () -> Unit) {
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
            onOpenUnits = onOpenUnits,
        )
    }

    CategorySheetHost(
        state = sheetState,
        onDismiss = viewModel::dismissSheet,
        onNameChange = viewModel::onNameChange,
        onColorChange = viewModel::onColorChange,
        onSave = viewModel::save,
        onConfirmDelete = viewModel::confirmDelete,
    )
}

@Composable
private fun CategoryLazyList(
    categories: List<Category>,
    canManage: Boolean,
    onCreate: () -> Unit,
    onEdit: (Category) -> Unit,
    onDelete: (Category) -> Unit,
    onOpenUnits: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        item(key = "head") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${categories.size} kategori",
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
                        Text("Kategori baru", style = MaterialTheme.typography.labelMedium, color = LarisTheme.colors.accent)
                    }
                }
            }
        }
        items(categories, key = { it.id }) { CategoryRow(it, canManage, onEdit, onDelete) }
        item(key = "units") { UnitsLink(onOpenUnits) }
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    canManage: Boolean,
    onEdit: (Category) -> Unit,
    onDelete: (Category) -> Unit,
) {
    ListCard {
        Thumbnail(
            fallbackIcon = Icons.Outlined.Sell,
            toneKey = category.id,
            size = 42.dp,
            containerColor = parseHexColor(category.warna),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(category.nama, style = MaterialTheme.typography.titleMedium)
            Text(
                if (category.jumlahProduk == 0) "Belum ada produk" else "${category.jumlahProduk} produk",
                style = MaterialTheme.typography.bodySmall,
                color = LarisTheme.colors.ink3,
            )
        }
        if (canManage) {
            SquareIconButton(Icons.Outlined.Edit, "Ubah ${category.nama}", { onEdit(category) }, flat = true, size = 36.dp)
            SquareIconButton(Icons.Outlined.Delete, "Hapus ${category.nama}", { onDelete(category) }, flat = true, size = 36.dp)
        }
    }
}

@Composable
private fun UnitsLink(onClick: () -> Unit) {
    ListCard(onClick = onClick) {
        Thumbnail(fallbackIcon = Icons.Outlined.Straighten, toneKey = 0, size = 42.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Satuan produk", style = MaterialTheme.typography.titleMedium)
            Text("Pcs, kg, liter, dan satuan lainnya", style = MaterialTheme.typography.bodySmall, color = LarisTheme.colors.ink3)
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = LarisTheme.colors.ink3)
    }
}
