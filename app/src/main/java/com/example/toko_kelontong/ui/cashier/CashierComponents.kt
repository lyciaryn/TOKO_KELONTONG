package com.example.toko_kelontong.ui.cashier

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.components.FavrPegas
import kotlinx.coroutines.launch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.AksiToast
import com.example.toko_kelontong.ui.components.JenisToast
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.theme.Elevation
import com.example.toko_kelontong.ui.theme.FavrDimens
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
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
    val colors = FavrTheme.colors
    BoxWithConstraints(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(colors.tones[toneKey.mod(colors.tones.size)]),
        contentAlignment = Alignment.Center,
    ) {
        // Ikon mengikuti besar kotak, seperti ".thumb.sq" (38) dan ".thumb" (24) di prototype.
        Icon(FavrIcons.Box, null, Modifier.size((maxWidth * 0.4f).coerceIn(22.dp, 38.dp)), tint = colors.onAccent)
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

/** Bar gelap di atas navbar yang merangkum isi keranjang. */
@Composable
fun CartBar(
    itemCount: Double,
    productCount: Int,
    total: Double,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    /** Posisi tengah kotak jumlah (koordinat root), tujuan animasi "terbang ke keranjang". */
    onPosisiJumlah: (Offset) -> Unit = {},
    /** Naik setiap ada produk yang mendarat, untuk memantulkan kotak jumlah. */
    pantul: Int = 0,
) {
    val colors = FavrTheme.colors
    val shape = MaterialTheme.shapes.extraLarge
    val kurangiGerak = rememberKurangiGerak()
    val skala = remember { Animatable(1f) }
    val putar = remember { Animatable(0f) }
    LaunchedEffect(pantul) {
        if (pantul > 0 && !kurangiGerak) {
            launch { skala.animateTo(1.28f, tween(150)); skala.animateTo(1f, tween(230, easing = FavrPegas)) }
            putar.animateTo(-6f, tween(150)); putar.animateTo(0f, tween(230, easing = FavrPegas))
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(shape, Elevation.Floating)
            .clip(shape)
            .background(colors.hero)
            .padding(start = 10.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FavrDimens.sectionSpacing),
    ) {
        Box(
            Modifier
                .onGloballyPositioned {
                    val p = it.positionInRoot()
                    onPosisiJumlah(Offset(p.x + it.size.width / 2f, p.y + it.size.height / 2f))
                }
                .graphicsLayer {
                    scaleX = skala.value
                    scaleY = skala.value
                    rotationZ = putar.value
                }
                .size(42.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(formatQuantity(itemCount), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, fontSize = 16.sp), color = colors.onAccent)
        }
        Column(Modifier.weight(1f)) {
            Text(
                "$productCount produk di keranjang",
                style = MaterialTheme.typography.bodySmall,
                color = HeroTeks.copy(alpha = 0.6f),
            )
            Text(formatRupiah(total), style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp), color = HeroTeks)
        }
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(HeroTeks.copy(alpha = 0.1f))
                .clickable(onClick = onNext)
                .padding(start = 16.dp, end = 12.dp, top = 13.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Lanjut", style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp), color = HeroTeks)
            Icon(FavrIcons.ChevR, null, Modifier.size(17.dp), tint = HeroTeks)
        }
    }
}

/** Teks di atas kartu gelap (hero-fg), sama di tema terang dan gelap. */
private val HeroTeks = androidx.compose.ui.graphics.Color(0xFFF6F5FA)

/** Satu baris label-nilai di kartu ringkasan/struk. */
@Composable
fun SummaryRow(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = FavrTheme.colors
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
            .kaca(shape),
        shape = shape,
        color = Color.Transparent,
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}
