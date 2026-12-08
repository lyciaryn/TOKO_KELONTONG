package com.example.toko_kelontong.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.AksiToast
import com.example.toko_kelontong.ui.components.JenisToast
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** Mengumpulkan event satu kali dari ViewModel: pesan -> Toast, Saved -> [onSaved]. */
@Composable
fun CashierEventEffect(viewModel: CashierViewModel, onSaved: () -> Unit = {}) {
    val toast = LocalToast.current
    val currentOnSaved by rememberUpdatedState(onSaved)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CashierEvent.Message ->
                    toast.tampilkan(event.text, if (event.isError) JenisToast.Error else JenisToast.Info)
                CashierEvent.Saved -> currentOnSaved()
                is CashierEvent.Removed -> toast.tampilkan(
                    "${event.item.namaProduk} dihapus dari keranjang",
                    JenisToast.Info,
                    AksiToast("Urungkan") { viewModel.undoRemove(event.item) },
                )
            }
        }
    }
}

/** Indikator 3 langkah kasir. [current] bernilai 1..3. */
@Composable
fun StepIndicator(current: Int, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    val labels = listOf("1. Pilih produk", "2. Keranjang", "3. Bayar")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LarisDimens.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing),
    ) {
        labels.forEachIndexed { index, label ->
            val step = index + 1
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(if (step <= current) colors.ink else colors.track),
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (step == current) colors.ink else colors.ink3,
                    maxLines = 1,
                )
            }
        }
    }
}

private const val PLACEHOLDER_IMAGE_HOST = "placehold.co"

/** Gambar placeholder dari seeder disembunyikan, sama seperti di tab Produk. */
internal fun realPhotoUrl(url: String?): String? =
    url?.takeUnless { it.toHttpUrlOrNull()?.host == PLACEHOLDER_IMAGE_HOST }

/** Kotak gambar produk; bila tidak ada foto, tampil ikon di atas warna kategori. */
@Composable
fun ProductImage(
    imageUrl: String?,
    toneKey: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    BoxWithConstraints(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(colors.tones[toneKey.mod(colors.tones.size)]),
        contentAlignment = Alignment.Center,
    ) {
        // Ikon mengikuti besar kotak, seperti ".thumb.sq" (38) dan ".thumb" (24) di prototype.
        Icon(LarisIcons.Box, null, Modifier.size((maxWidth * 0.4f).coerceIn(22.dp, 38.dp)), tint = colors.onAccent)
        val url = realPhotoUrl(imageUrl)
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    qtyInCart: Double,
    locked: Boolean,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val shape = MaterialTheme.shapes.large
    val outOfStock = product.stokHabis || product.stok <= 0
    // Hitung dari keranjang terbaru agar label langsung berubah saat produk ditambah.
    val available = (product.stok - qtyInCart).coerceAtLeast(0.0)
    val allInCart = !outOfStock && available <= 0.0
    val unit = product.satuan?.singkatan.orEmpty()

    Surface(
        onClick = onAdd,
        modifier = modifier
            .softShadow(shape)
            .alpha(if (outOfStock || locked) 0.55f else 1f),
        shape = shape,
        color = colors.card,
    ) {
        Column(Modifier.padding(10.dp)) {
            Box {
                ProductImage(
                    imageUrl = product.gambar,
                    toneKey = product.category?.id ?: 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.25f),
                )
                if (qtyInCart > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        shape = MaterialTheme.shapes.small,
                        color = colors.card,
                        contentColor = colors.ink,
                    ) {
                        Text(
                            formatQuantity(qtyInCart),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                product.nama,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(formatRupiah(product.hargaJual), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = when {
                            outOfStock -> "Stok habis"
                            allInCart -> "Semua sudah di keranjang"
                            else -> "Tersedia ${formatQuantity(available)} $unit"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            outOfStock -> colors.danger
                            product.stokMenipis -> colors.onLime
                            else -> colors.ink3
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(colors.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(LarisIcons.Plus, "Tambah ${product.nama}", Modifier.size(20.dp), tint = colors.onAccent)
                }
            }
        }
    }
}

/** Bar gelap di atas navbar yang merangkum isi keranjang. */
@Composable
fun CartBar(
    itemCount: Double,
    productCount: Int,
    total: Double,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LarisTheme.colors
    val shape = MaterialTheme.shapes.extraLarge
    Row(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(shape, Elevation.Floating)
            .clip(shape)
            .background(colors.ink)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LarisDimens.sectionSpacing),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(formatQuantity(itemCount), style = MaterialTheme.typography.titleLarge, color = colors.onAccent)
        }
        Column(Modifier.weight(1f)) {
            Text(
                "$productCount produk di keranjang",
                style = MaterialTheme.typography.bodySmall,
                color = colors.paper.copy(alpha = 0.7f),
            )
            Text(formatRupiah(total), style = MaterialTheme.typography.titleLarge, color = colors.paper)
        }
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(colors.paper)
                .clickable(onClick = onNext)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Lanjut", style = MaterialTheme.typography.labelLarge, color = colors.ink)
            Icon(LarisIcons.ChevR, null, Modifier.size(18.dp), tint = colors.ink)
        }
    }
}

/** Satu baris label-nilai di kartu ringkasan/struk. */
@Composable
fun SummaryRow(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LarisTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
        Text(value, style = MaterialTheme.typography.bodySmall, color = colors.ink)
    }
}

/** Kartu putih membulat berbayang untuk ringkasan. */
@Composable
fun CashierCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shape = MaterialTheme.shapes.large
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(shape),
        shape = shape,
        color = LarisTheme.colors.card,
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}
