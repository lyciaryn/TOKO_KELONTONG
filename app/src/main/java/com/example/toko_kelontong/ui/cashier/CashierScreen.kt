package com.example.toko_kelontong.ui.cashier

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.ui.components.EmptyState
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.FilterChipRow
import com.example.toko_kelontong.ui.components.FilterOption
import com.example.toko_kelontong.ui.components.LimeNote
import com.example.toko_kelontong.ui.components.LocalScreenBottomInset
import com.example.toko_kelontong.ui.components.ScreenHeader
import com.example.toko_kelontong.ui.components.SearchField
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme

/** Langkah 1 dari 3: pilih produk. Layar tab, jadi navbar tampil di bawah. */
@Composable
fun CashierScreen(
    viewModel: CashierViewModel,
    onNext: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val products = viewModel.products.collectAsLazyPagingItems()
    val bottomInset = LocalScreenBottomInset.current
    val hasCart = state.cart.items.isNotEmpty()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.onPickScreenShown() }
    // Setelah transaksi tersimpan, stok di server berubah -> muat ulang grid.
    LaunchedEffect(state.productsVersion) { if (state.productsVersion > 0) products.refresh() }
    CashierEventEffect(viewModel)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Kasir",
                subtitle = "Catat penjualan dalam 3 langkah",
                actions = {
                    SquareIconButton(
                        LarisIcons.Scan,
                        "Scan barcode",
                        onClick = {
                            if (viewModel.canScan()) {
                                scanBarcode(context, viewModel::onBarcodeScanned, viewModel::onScanFailed)
                            }
                        },
                        primary = true,
                    )
                },
            )
            StepIndicator(current = 1)
            SearchField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Cari produk atau ketik barcode",
                onSearch = viewModel::onSearchSubmit,
                modifier = Modifier.padding(
                    start = LarisDimens.screenPadding,
                    end = LarisDimens.screenPadding,
                    top = LarisDimens.sectionSpacing,
                ),
            )
            state.categories?.let { categories ->
                FilterChipRow(
                    options = categories.toFilterOptions(),
                    selectedId = state.categoryId,
                    onSelect = viewModel::onCategoryChange,
                    modifier = Modifier.padding(top = LarisDimens.sectionSpacing),
                )
            }
            if (!state.storeOpen) {
                LimeNote(
                    text = closedNote(state.closedMessage),
                    icon = LarisIcons.Lock,
                    modifier = Modifier.padding(
                        start = LarisDimens.screenPadding,
                        end = LarisDimens.screenPadding,
                        top = LarisDimens.sectionSpacing,
                    ),
                )
            }

            val refresh = products.loadState.refresh
            when {
                refresh is LoadState.Loading && products.itemCount == 0 ->
                    SkeletonList(Modifier.padding(top = LarisDimens.sectionSpacing))
                refresh is LoadState.Error && products.itemCount == 0 ->
                    ErrorState(refresh.error.message ?: "Gagal memuat produk.", onRetry = products::retry)
                refresh is LoadState.NotLoading && products.itemCount == 0 ->
                    if (state.search.isBlank()) {
                        EmptyState(LarisIcons.Box, "Belum ada produk", "Produk yang ditambahkan pemilik akan tampil di sini.")
                    } else {
                        EmptyState(LarisIcons.Search, "Tidak ada “${state.search.trim()}”", "Coba kata lain atau periksa barcode.")
                    }
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = LarisDimens.screenPadding,
                        end = LarisDimens.screenPadding,
                        top = LarisDimens.sectionSpacing,
                        bottom = bottomInset + if (hasCart) CART_BAR_SPACE else 0.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
                    verticalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
                ) {
                    items(count = products.itemCount, key = products.itemKey { it.id }) { index ->
                        val product = products[index] ?: return@items
                        ProductCard(
                            product = product,
                            qtyInCart = state.qtyInCart(product.id),
                            locked = !state.storeOpen,
                            onAdd = { viewModel.addProduct(product) },
                        )
                    }
                    if (products.loadState.append is LoadState.Loading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }
        }

        when {
            hasCart -> CartBar(
                itemCount = state.cart.jumlahItem,
                productCount = state.cart.jumlahProduk,
                total = state.cart.total,
                onNext = onNext,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = LarisDimens.screenPadding)
                    .padding(bottom = bottomInset - CART_BAR_OVERLAP),
            )
            else -> PetunjukKeranjang(
                teks = if (state.storeOpen) "Ketuk produk untuk menambahkannya ke keranjang" else "Toko tutup · transaksi baru dikunci",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = LarisDimens.screenPadding)
                    .padding(bottom = bottomInset - CART_BAR_OVERLAP),
            )
        }
    }
}

/** Ruang di bawah grid agar kartu terakhir tidak tertutup bar keranjang. */
private val CART_BAR_SPACE = 84.dp

/** Bar keranjang duduk tepat di atas navbar (memakai sebagian jarak kosong di atas navbar). */
private val CART_BAR_OVERLAP = 20.dp

private fun CategoryList.toFilterOptions(): List<FilterOption> =
    listOf(FilterOption(null, "Semua", totalProduk)) +
        data.map { FilterOption(it.id, it.nama, it.jumlahProduk) }

private fun closedNote(message: String): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("Toko sedang tutup. ") }
    append(message.removePrefix("Toko sedang tutup. "))
}

/** ".cartbar.empty": pil kaca tipis di atas tab saat keranjang kosong. */
@Composable
private fun PetunjukKeranjang(teks: String, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth().height(46.dp),
        shape = RoundedCornerShape(21.dp),
        color = colors.card.copy(alpha = 0.85f),
        contentColor = colors.ink2,
        border = BorderStroke(1.5.dp, colors.line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(teks, style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
        }
    }
}
