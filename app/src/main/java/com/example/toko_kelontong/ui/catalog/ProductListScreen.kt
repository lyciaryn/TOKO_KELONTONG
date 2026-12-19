package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.PaddingValues
import com.example.toko_kelontong.ui.components.rememberStatusCari
import com.example.toko_kelontong.ui.components.BarisCari
import com.example.toko_kelontong.ui.components.TombolCari
import com.example.toko_kelontong.ui.components.ScreenHeader
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.repository.ProductFilter
import com.example.toko_kelontong.data.repository.ProductSort
import com.example.toko_kelontong.data.repository.StatusStok
import com.example.toko_kelontong.ui.components.FieldLink
import com.example.toko_kelontong.ui.components.warnaKategori
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.components.AddFab
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.SkeletonChipRow
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SkeletonRow
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.screenContentPadding
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme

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
    onKelolaKategori: () -> Unit,
) {
    val filter by productViewModel.filter.collectAsStateWithLifecycle()
    val sort by productViewModel.sort.collectAsStateWithLifecycle()
    val draft by productViewModel.draft.collectAsStateWithLifecycle()
    val categoryState by categoryViewModel.categories.collectAsStateWithLifecycle()
    val products = productViewModel.products.collectAsLazyPagingItems()
    val summary by productViewModel.summary.collectAsStateWithLifecycle()
    val overview = (categoryState as? UiState.Success)?.data
    val jumlahFilter = (if (filter.status != StatusStok.Semua) 1 else 0) + (if (sort != ProductSort.Name) 1 else 0)

    val cari = rememberStatusCari(filter.search)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Produk",
                subtitle = overview?.let { "${it.totalProduk} produk · ${it.data.size} kategori" },
                isSubtitleLoading = overview == null,
                actions = {
                    Row(horizontalArrangement = Arrangement.spacedBy(FavrDimens.itemSpacing)) {
                        TombolCari(cari, onHapus = { productViewModel.onSearchChange("") }, label = "Cari produk")
                        if (canManage) SquareIconButton(FavrIcons.Upload, "Impor produk", onOpenImport)
                    }
                },
            )
            if (categoryState is UiState.Loading) {
                SkeletonChipRow()
            }
            if (overview != null) {
                BarisKategori(
                    chips = overview.toChips(),
                    terpilih = filter.categoryId,
                    onPilih = productViewModel::onCategoryChange,
                    jumlahFilter = jumlahFilter,
                    onFilter = productViewModel::bukaFilter,
                )
            }
            // Kolom cari muncul di baris sendiri di bawah chip, tidak menutupi judul atau chip.
            BarisCari(
                status = cari,
                value = filter.search,
                onValueChange = productViewModel::onSearchChange,
                placeholder = "Cari nama produk atau barcode",
                jarak = PaddingValues(start = FavrDimens.screenPadding, end = FavrDimens.screenPadding, top = 2.dp, bottom = FavrDimens.sectionSpacing),
            )
            ProductResults(
                products = products,
                filter = filter,
                summaryText = summary?.toText(overview).orEmpty(),
                adaFilter = jumlahFilter > 0,
                onHapusFilter = productViewModel::hapusFilter,
                onEdit = if (canManage) onEdit else onLihat,
                onRefresh = {
                    products.refresh()
                    categoryViewModel.load()
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp),
                onAdd = onAdd.takeIf { canManage },
                onAddDenganNama = onAddDenganNama.takeIf { canManage },
            )
        }
        if (canManage) AddFab("Tambah produk", onAdd, label = "Produk")
    }

    draft?.let { d ->
        LembarFilterProduk(
            draft = d,
            categories = overview,
            canManage = canManage,
            onChange = productViewModel::ubahDraft,
            onReset = productViewModel::aturUlangDraft,
            onApply = productViewModel::terapkanDraft,
            onKelolaKategori = {
                productViewModel.tutupFilter()
                onKelolaKategori()
            },
            onDismiss = productViewModel::tutupFilter,
        )
    }
}

@Composable
private fun CategoryList.toChips(): List<KategoriChip> =
    listOf(KategoriChip(null, "Semua", totalProduk, null)) +
        data.map { KategoriChip(it.id, it.nama, it.jumlahProduk, warnaKategori(it.id)) }

private fun ProductSummary.toText(categories: CategoryList?): String {
    val search = filter.search.trim()
    val category = categories?.data?.firstOrNull { it.id == filter.categoryId }?.nama
    return buildString {
        append("$total produk")
        if (search.isNotEmpty()) append(" cocok dengan “$search”")
        if (category != null) append(" di $category")
        if (filter.status != StatusStok.Semua) append(" · ${filter.status.label}")
        if (sort != ProductSort.Name) append(" · urut ${sort.label.lowercase()}")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductResults(
    products: LazyPagingItems<Product>,
    filter: ProductFilter,
    summaryText: String,
    adaFilter: Boolean,
    onHapusFilter: () -> Unit,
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
            !isEmpty -> ProductLazyList(products, filter.search, summaryText, adaFilter, onHapusFilter, onEdit)
            refresh is LoadState.NotLoading && products.loadState.append.endOfPaginationReached ->
                EmptyProducts(filter, onAdd, onAddDenganNama, onHapusFilter)
            else -> SkeletonList()
        }
    }
}

@Composable
private fun EmptyProducts(
    filter: ProductFilter,
    onAdd: (() -> Unit)?,
    onAddDenganNama: ((String) -> Unit)?,
    onHapusFilter: () -> Unit,
) {
    val kata = filter.search.trim()
    if (filter.status != StatusStok.Semua) {
        EmptyState(
            icon = FavrIcons.Box,
            title = "Tidak ada produk dengan status ini",
            message = "Tidak ada produk ${filter.status.label.lowercase()} di sini.",
        ) {
            SmallButton("Hapus filter", onClick = onHapusFilter)
        }
    } else if (kata.isNotEmpty()) {
        EmptyState(
            icon = FavrIcons.Search,
            title = "Tidak ada “$kata”",
            message = "Periksa ejaan atau coba kata kunci lain.",
        ) {
            onAddDenganNama?.let { tambah ->
                // Kata kunci panjang dipotong supaya tombol tetap satu baris, sama seperti prototype.
                val label = if (kata.length > 18) kata.take(18) + "…" else kata
                SmallButton("Tambah “$label”", onClick = { tambah(kata) }, icon = FavrIcons.Plus)
            }
        }
    } else {
        EmptyState(
            icon = FavrIcons.Box,
            title = if (filter.categoryId == null) "Belum ada produk" else "Kategori ini masih kosong",
            message = "Produk yang ditambahkan akan tampil di sini.",
        ) {
            onAdd?.let { SmallButton("Tambah produk", onClick = it, icon = FavrIcons.Plus) }
        }
    }
}

@Composable
private fun ProductLazyList(
    products: LazyPagingItems<Product>,
    searchTerm: String,
    summaryText: String,
    adaFilter: Boolean,
    onHapusFilter: () -> Unit,
    onEdit: ((Product) -> Unit)?,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = screenContentPadding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "summary", contentType = "summary") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
                    .padding(bottom = 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    summaryText,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                    color = FavrTheme.colors.ink3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (adaFilter) FieldLink("Hapus filter", onHapusFilter)
            }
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
                    color = FavrTheme.colors.ink3,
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
