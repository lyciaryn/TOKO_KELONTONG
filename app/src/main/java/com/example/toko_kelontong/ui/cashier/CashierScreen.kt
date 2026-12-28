package com.example.toko_kelontong.ui.cashier

import com.example.toko_kelontong.ui.components.rememberStatusCari
import com.example.toko_kelontong.ui.components.BarisCari
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.repository.Ketersediaan
import com.example.toko_kelontong.data.repository.ProductSort
import com.example.toko_kelontong.ui.catalog.KategoriChip
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.components.KotakIsometrik
import com.example.toko_kelontong.ui.components.SmallButton
import com.example.toko_kelontong.ui.components.warnaKategori
import kotlin.math.roundToInt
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
import com.example.toko_kelontong.ui.components.LimeNote
import com.example.toko_kelontong.ui.components.LocalScreenBottomInset
import com.example.toko_kelontong.ui.components.ScreenHeader
import com.example.toko_kelontong.ui.components.SkeletonList
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme

/** Langkah 1 dari 3: pilih produk. Layar tab, jadi navbar tampil di bawah. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CashierScreen(
    viewModel: CashierViewModel,
    onNext: () -> Unit,
    onOpenScanner: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val products = viewModel.products.collectAsLazyPagingItems()
    val bottomInset = LocalScreenBottomInset.current
    val hasCart = state.cart.items.isNotEmpty()
    val kurangiGerak = rememberKurangiGerak()

    // Animasi "terbang ke keranjang": kotak produk melengkung dari kartu ke kotak jumlah.
    var tujuan by remember { mutableStateOf<Offset?>(null) }
    var pantul by remember { mutableIntStateOf(0) }
    val penerbang = remember { mutableStateListOf<Penerbang>() }
    var asalBox by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(Unit) { viewModel.onPickScreenShown() }
    // Setelah transaksi tersimpan, stok di server berubah -> muat ulang grid.
    LaunchedEffect(state.productsVersion) { if (state.productsVersion > 0) products.refresh() }
    CashierEventEffect(viewModel)

    val cari = rememberStatusCari(state.search)

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { asalBox = it.positionInRoot() },
    ) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = "Kasir",
                subtitle = "Catat penjualan dalam 3 langkah",
                actions = {
                    SquareIconButton(
                        FavrIcons.Scan,
                        "Scan barcode",
                        onClick = { if (viewModel.canScan()) onOpenScanner() },
                        primary = true,
                    )
                },
            )
            LangkahKasir(
                current = 1,
                jumlahKeranjang = state.cart.jumlahItem,
                onLangkah = { if (it == 2) onNext() },
            )
            KasirTool(
                cari = cari,
                onHapusCari = { viewModel.onSearchChange("") },
                chips = state.categories?.toChips().orEmpty(),
                terpilih = state.categoryId,
                onPilih = viewModel::onCategoryChange,
                jumlahFilter = state.jumlahFilter,
                onFilter = viewModel::bukaAturLayar,
            )
            // Kolom cari di baris sendiri, di bawah chip; chip dan filter tetap bisa dipakai.
            BarisCari(
                status = cari,
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Cari nama atau ketik barcode",
                jumlahHasil = state.jumlahProduk,
                onSearch = viewModel::onSearchSubmit,
                jarak = PaddingValues(start = FavrDimens.screenPadding, end = FavrDimens.screenPadding, top = 2.dp),
            )
            if (!state.storeOpen) {
                LimeNote(
                    text = closedNote(state.closedMessage),
                    icon = FavrIcons.Lock,
                    modifier = Modifier.padding(
                        start = FavrDimens.screenPadding,
                        end = FavrDimens.screenPadding,
                        top = FavrDimens.sectionSpacing,
                    ),
                )
            }
            BarisRingkasan(state, viewModel)

            val refresh = products.loadState.refresh
            when {
                refresh is LoadState.Loading && products.itemCount == 0 ->
                    SkeletonList(Modifier.padding(top = FavrDimens.sectionSpacing))
                refresh is LoadState.Error && products.itemCount == 0 ->
                    ErrorState(refresh.error.message ?: "Gagal memuat produk.", onRetry = products::retry)
                refresh is LoadState.NotLoading && products.itemCount == 0 -> KasirKosong(state, viewModel)
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(if (state.ringkas) 3 else 2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = FavrDimens.screenPadding,
                        end = FavrDimens.screenPadding,
                        top = 2.dp,
                        bottom = bottomInset + if (hasCart) CART_BAR_SPACE else 0.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(if (state.ringkas) 9.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(if (state.ringkas) 12.dp else 14.dp),
                ) {
                    items(count = products.itemCount, key = products.itemKey { it.id }) { index ->
                        val product = products[index] ?: return@items
                        KartuKasir3D(
                            product = product,
                            qtyInCart = state.qtyInCart(product.id),
                            locked = !state.storeOpen,
                            ringkas = state.ringkas,
                            searchTerm = state.search,
                            onAdd = { asal ->
                                val bisa = state.storeOpen && !product.stokHabis &&
                                    product.stok - state.qtyInCart(product.id) > 0
                                val ke = tujuan
                                if (bisa && ke != null && !kurangiGerak) {
                                    penerbang += Penerbang(System.nanoTime(), product, asal - asalBox, ke - asalBox)
                                }
                                viewModel.addProduct(product)
                            },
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
                onPosisiJumlah = { tujuan = it },
                pantul = pantul,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = FavrDimens.screenPadding)
                    .padding(bottom = bottomInset - CART_BAR_OVERLAP),
            )
            else -> {
                tujuan = null
                PetunjukKeranjang(
                    teks = if (state.storeOpen) "Ketuk produk untuk menambahkannya ke keranjang" else "Toko tutup · transaksi baru dikunci",
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = FavrDimens.screenPadding)
                        .padding(bottom = bottomInset - CART_BAR_OVERLAP),
                )
            }
        }

        penerbang.forEach { p ->
            key(p.id) {
                KotakTerbang(p) {
                    penerbang.remove(p)
                    pantul++
                }
            }
        }
    }

    state.draft?.let { d ->
        LembarAturKasir(
            draft = d,
            categories = state.categories,
            onChange = viewModel::ubahDraft,
            onReset = viewModel::aturUlangDraft,
            onApply = viewModel::terapkanDraft,
            onDismiss = viewModel::tutupAturLayar,
        )
    }
}

/** Baris "N produk" + lencana filter aktif yang bisa diketuk untuk dihapus (".kmeta"). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarisRingkasan(state: CashierUiState, viewModel: CashierViewModel) {
    val colors = FavrTheme.colors
    val jumlah = state.jumlahProduk ?: return
    val kategori = state.categories?.data?.firstOrNull { it.id == state.categoryId }?.nama
    val kata = state.search.trim()
    FlowRow(
        Modifier
            .fillMaxWidth()
            .padding(start = FavrDimens.screenPadding + 2.dp, end = FavrDimens.screenPadding + 2.dp, top = 8.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            buildString {
                append("$jumlah produk")
                if (kata.isNotEmpty()) append(" cocok “$kata”")
                if (kategori != null) append(" · $kategori")
            },
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
            color = colors.ink3,
            modifier = Modifier.weight(1f),
        )
        if (state.ketersediaan != Ketersediaan.Semua) LencanaFilter(state.ketersediaan.label, viewModel::hapusKetersediaan)
        if (state.urut != ProductSort.Terlaris) LencanaFilter("Urut ${state.urut.labelKasir.first.lowercase()}", viewModel::hapusUrutan)
    }
}

@Composable
private fun KasirKosong(state: CashierUiState, viewModel: CashierViewModel) {
    val kata = state.search.trim()
    when {
        state.ketersediaan == Ketersediaan.DiKeranjang && state.cart.items.isEmpty() ->
            EmptyState(FavrIcons.Basket, "Keranjang masih kosong", "Ganti ketersediaan ke Semua untuk memilih produk.") {
                SmallButton("Tampilkan semua", onClick = viewModel::hapusKetersediaan)
            }
        state.ketersediaan != Ketersediaan.Semua ->
            EmptyState(FavrIcons.Box, "Tidak ada yang cocok dengan filter", "Tidak ada produk “${state.ketersediaan.label.lowercase()}” di sini.") {
                SmallButton("Hapus filter", onClick = viewModel::hapusKetersediaan)
            }
        kata.isNotEmpty() -> EmptyState(FavrIcons.Search, "Tidak ada “$kata”", "Coba kata kunci lain, atau scan barcode produk.")
        else -> EmptyState(FavrIcons.Box, "Belum ada produk", "Produk yang ditambahkan pemilik akan tampil di sini.")
    }
}

/** Satu kotak yang sedang terbang dari kartu ke keranjang (posisi relatif terhadap layar kasir). */
private data class Penerbang(val id: Long, val product: Product, val asal: Offset, val tujuan: Offset)

/**
 * Kotak isometrik terbang melengkung (naik dulu, lalu turun ke kotak jumlah) sambil mengecil
 * dan berputar, 640ms, seperti flyToCart() di prototype. Setelah mendarat [onSelesai] dipanggil.
 */
@Composable
private fun KotakTerbang(p: Penerbang, onSelesai: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        t.animateTo(1f, tween(640, easing = CubicBezierEasing(0.45f, 0f, 0.25f, 1f)))
        onSelesai()
    }
    val d = p.tujuan - p.asal
    val tengah = Offset(d.x * 0.35f, minOf(d.y * 0.2f, -40f * LocalDensity.current.density) - 60f * LocalDensity.current.density)
    val v = t.value
    // Dua potong lintasan: 0..0.42 ke titik tengah, 0.42..1 ke tujuan.
    val (posisi, skala, putar) = if (v < 0.42f) {
        val k = v / 0.42f
        Triple(tengah * k, 1f - 0.1f * k, -14f * k)
    } else {
        val k = (v - 0.42f) / 0.58f
        Triple(tengah + (d - tengah) * k, 0.9f - 0.62f * k, -14f + 22f * k)
    }
    val ukuran = 58.dp
    val setengah = with(LocalDensity.current) { (ukuran / 2).toPx() }
    Box(
        Modifier
            .offset { IntOffset((p.asal.x + posisi.x - setengah).roundToInt(), (p.asal.y + posisi.y - setengah).roundToInt()) }
            .size(ukuran)
            .graphicsLayer {
                scaleX = skala
                scaleY = skala
                rotationZ = putar
                alpha = if (v > 0.9f) 0.85f else 1f
            },
        contentAlignment = Alignment.Center,
    ) {
        KotakIsometrik(warnaKategori(p.product.category?.id), ukuran = ukuran)
    }
}

/** Ruang di bawah grid agar kartu terakhir tidak tertutup bar keranjang. */
private val CART_BAR_SPACE = 84.dp

/** Bar keranjang duduk tepat di atas navbar (memakai sebagian jarak kosong di atas navbar). */
private val CART_BAR_OVERLAP = 20.dp

@Composable
private fun CategoryList.toChips(): List<KategoriChip> =
    listOf(KategoriChip(null, "Semua", totalProduk, null)) +
        data.map { KategoriChip(it.id, it.nama, it.jumlahProduk, warnaKategori(it.id)) }

private fun closedNote(message: String): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("Toko sedang tutup. ") }
    append(message.removePrefix("Toko sedang tutup. "))
}

/** ".cartbar.empty": pil kaca tipis di atas tab saat keranjang kosong. */
@Composable
private fun PetunjukKeranjang(teks: String, modifier: Modifier = Modifier) {
    val colors = FavrTheme.colors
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
