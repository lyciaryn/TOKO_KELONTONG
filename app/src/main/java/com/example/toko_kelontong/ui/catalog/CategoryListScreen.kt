package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Category
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.ListCard
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun CategoryListScreen(viewModel: CategoryViewModel, onBack: () -> Unit) {
    val state by viewModel.categories.collectAsStateWithLifecycle()
    val count = (state as? UiState.Success)?.data?.data?.size

    ScreenLayout(title = "Kategori", subtitle = count?.let { "$it kategori" }, onBack = onBack) {
        when (val current = state) {
            UiState.Loading -> SkeletonList()
            UiState.Empty -> EmptyState(
                icon = Icons.Outlined.Category,
                title = "Belum ada kategori",
                message = "Kategori yang ditambahkan akan tampil di sini.",
            )
            is UiState.Error -> ErrorState(current.message, viewModel::load)
            is UiState.Success -> CategoryLazyList(current.data.data)
        }
    }
}

@Composable
private fun CategoryLazyList(categories: List<Category>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        items(categories, key = { it.id }) { CategoryRow(it) }
    }
}

@Composable
private fun CategoryRow(category: Category) {
    ListCard {
        Thumbnail(fallbackIcon = Icons.Outlined.Sell, toneKey = category.id, size = 42.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(category.nama, style = MaterialTheme.typography.titleMedium)
            Text(
                if (category.jumlahProduk == 0) "Belum ada produk" else "${category.jumlahProduk} produk",
                style = MaterialTheme.typography.bodySmall,
                color = LarisTheme.colors.ink3,
            )
        }
    }
}
