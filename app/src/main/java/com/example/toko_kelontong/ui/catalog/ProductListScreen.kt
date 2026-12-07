package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.repository.ProductFilter
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.AddFab
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.FilterChipRow
import com.example.toko_kelontong.ui.components.FilterOption
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.SearchField
import com.example.toko_kelontong.ui.components.SkeletonChipRow
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SkeletonRow
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme

@Composable
fun ProductListScreen(
    productViewModel: ProductViewModel,
    categoryViewModel: CategoryViewModel,
    canManage: Boolean,
    onAdd: () -> Unit,
    /** Pemilik: tombol "Tambah “kata kunci”" saat pencarian tidak menemukan produk. */
    onAddDenganNama: (String) -> Unit,
    onEdit: (Product) -> Unit,
    /** Kasir: buka lembar detail produk (pemilik langsung ke form ubah). */
    onLihat: (Product) -> Unit,
    onOpenImport: () -> Unit,
) {
    val filter by productViewModel.filter.collectAsStateWithLifecycle()
    val categoryState by categoryViewModel.categories.collectAsStateWithLifecycle()
    val products = productViewModel.products.collectAsLazyPagingItems()
    val summary by productViewModel.summary.collectAsStateWithLifecycle()
    val overview = (categoryState as? UiState.Success)?.data

    Box(Modifier.fillMaxSize()) {
        ScreenLayout(
            title = "Produk",
            subtitle = overview?.let { "${it.totalProduk} produk · ${it.data.size} kategori" },
            isSubtitleLoading = categoryState is UiState.Loading,
            actions = {
                if (canManage) SquareIconButton(Icons.Outlined.FileUpload, "Impor produk", onOpenImport)
            },
        ) {
            SearchField(
                value = filter.search,
                onValueChange = productViewModel::onSearchChange,
                placeholder = "Cari nama produk atau barcode",
                modifier = Modifier.padding(horizontal = LarisDimens.screenPadding),
            )
            if (categoryState is UiState.Loading) {
                SkeletonChipRow(Modifier.padding(top = LarisDimens.sectionSpacing))
            }
            if (overview != null) {
                FilterChipRow(
                    options = overview.toFilterOptions(),
                    selectedId = filter.categoryId,
                    onSelect = productViewModel::onCategoryChange,
                    modifier = Modifier.padding(top = LarisDimens.sectionSpacing),
                )
            }
            ProductResults(
                products = products,
                filter = filter,
                summaryText = summary?.toText(overview).orEmpty(),
                onEdit = if (canManage) onEdit else onLihat,
                onRefresh = {
                    products.refresh()
                    categoryViewModel.load()
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(top = LarisDimens.itemSpacing),
                onAdd = onAdd.takeIf { canManage },
                onAddDenganNama = onAddDenganNama.takeIf { canManage },
            )
        }
        if (canManage) AddFab("Tambah produk", onAdd)
    }
}

private fun CategoryList.toFilterOptions(): List<FilterOption> =
    listOf(FilterOption(null, "Semua", totalProduk)) +
        data.map { FilterOption(it.id, it.nama, it.jumlahProduk) }

private fun ProductSummary.toText(categories: CategoryList?): String {
    val search = filter.search.trim()
    val category = categories?.data?.firstOrNull { it.id == filter.categoryId }?.nama
    return buildString {
        append("$total produk")
        if (search.isNotEmpty()) append(" cocok dengan “$search”")
        if (category != null) append(" di $category")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductResults(
    products: LazyPagingItems<Product>,
    filter: ProductFilter,
    summaryText: String,
    onEdit: ((Product) -> Unit)?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onAdd: (() -> Unit)? = null,
    onAddDenganNama: ((String) -> Unit)? = null,
) {
    val refresh = products.loadState.refresh
    val isEmpty = products.itemCount == 0

    PullToRefreshBox(
        isRefreshing = !isEmpty && refresh is LoadState.Loading,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxWidth(),
    ) {
        when {
            refresh is LoadState.Error -> ErrorState(refresh.error.message.orEmpty(), onRefresh)
            !isEmpty -> ProductLazyList(products, filter.search, summaryText, onEdit)
            refresh is LoadState.NotLoading && products.loadState.append.endOfPaginationReached ->
                EmptyProducts(filter, onAdd, onAddDenganNama)
            else -> SkeletonList()
        }
    }
}

@Composable
private fun EmptyProducts(filter: ProductFilter, onAdd: (() -> Unit)?, onAddDenganNama: ((String) -> Unit)?) {
    val kata = filter.search.trim()
    if (kata.isNotEmpty()) {
        EmptyState(
            icon = Icons.Outlined.SearchOff,
            title = "Tidak ada “$kata”",
            message = "Periksa ejaan atau coba kata kunci lain.",
        ) {
            onAddDenganNama?.let { tambah ->
                // Kata kunci panjang dipotong supaya tombol tetap satu baris, sama seperti prototype.
                val label = if (kata.length > 18) kata.take(18) + "…" else kata
                SmallButton("Tambah “$label”", onClick = { tambah(kata) }, icon = Icons.Outlined.Add)
            }
        }
    } else {
        EmptyState(
            icon = Icons.Outlined.Inventory2,
            title = if (filter.categoryId == null) "Belum ada produk" else "Kategori ini masih kosong",
            message = "Produk yang ditambahkan akan tampil di sini.",
        ) {
            onAdd?.let { SmallButton("Tambah produk", onClick = it, icon = Icons.Outlined.Add) }
        }
    }
}

@Composable
private fun ProductLazyList(
    products: LazyPagingItems<Product>,
    searchTerm: String,
    summaryText: String,
    onEdit: ((Product) -> Unit)?,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(),
        verticalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        item(key = "summary", contentType = "summary") {
            Text(
                summaryText,
                style = MaterialTheme.typography.labelMedium,
                color = LarisTheme.colors.ink3,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
        }
        val prepend = products.loadState.prepend
        if (prepend is LoadState.Loading || prepend is LoadState.Error) {
            item(key = "prepend", contentType = "status") { PageStatus(prepend, products::retry) }
        }
        items(
            count = products.itemCount,
            key = products.itemKey { it.id },
            contentType = products.itemContentType { "product" },
        ) { index ->
            products[index]?.let { product ->
                ProductRow(product, searchTerm, onClick = onEdit?.let { { it(product) } })
            }
        }
        item(key = "append", contentType = "status") {
            PageStatus(products.loadState.append, products::retry) {
                Text(
                    "Semua produk sudah ditampilkan",
                    style = MaterialTheme.typography.bodySmall,
                    color = LarisTheme.colors.ink3,
                )
            }
        }
    }
}

@Composable
private fun PageStatus(
    state: LoadState,
    onRetry: () -> Unit,
    endContent: @Composable () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state is LoadState.Loading -> SkeletonRow(rememberSkeletonColor())
            state is LoadState.Error -> TextButton(onClick = onRetry) {
                Text("Gagal memuat. Coba lagi")
            }
            state.endOfPaginationReached -> endContent()
        }
    }
}
