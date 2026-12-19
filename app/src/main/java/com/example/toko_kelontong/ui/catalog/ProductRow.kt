package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.todayIso
import com.example.toko_kelontong.ui.components.Kartu3D
import com.example.toko_kelontong.ui.components.PillTone
import com.example.toko_kelontong.ui.components.StatusPill
import com.example.toko_kelontong.ui.components.ThumbnailIsometrik
import com.example.toko_kelontong.ui.components.nilaiAngkat
import com.example.toko_kelontong.ui.components.warnaKategori
import com.example.toko_kelontong.ui.theme.LarisTheme
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Baris produk 3D (".prow.p3d"): thumbnail kotak isometrik, nama + kategori, harga + pil stok.
 * Kartu turun dan miring saat ditekan, dan kotak di thumbnail ikut naik sedikit.
 */
@Composable
fun ProductRow(
    product: Product,
    searchTerm: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = LarisTheme.colors

    Kartu3D(onClick, modifier.fillMaxWidth(), onClickLabel = "Buka ${product.nama}") { ditekan ->
        Row(
            Modifier.padding(start = 12.dp, top = 12.dp, end = 14.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ThumbnailIsometrik(
                warna = warnaKategori(product.category?.id),
                imageUrl = product.photoUrl(),
                angkat = nilaiAngkat(ditekan),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    highlightMatch(product.nama, searchTerm, SpanStyle(colors.onAccent, background = colors.accent)),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                ProductMeta(product)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    formatRupiah(product.hargaJual),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                )
                StockPill(product)
            }
        }
    }
}

private const val PLACEHOLDER_IMAGE_HOST = "placehold.co"

internal fun Product.photoUrl(): String? =
    gambar?.takeUnless { it.toHttpUrlOrNull()?.host == PLACEHOLDER_IMAGE_HOST }

@Composable
private fun ProductMeta(product: Product) {
    val colors = LarisTheme.colors
    val expiry = expiryStatus(product.kedaluwarsa, todayIso())
    val meta = "${product.category?.nama ?: "Tanpa kategori"} · per ${product.satuan?.singkatan.orEmpty()}"

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            meta,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.bodySmall,
            color = colors.ink3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (expiry != null) {
            Text(" · ", style = MaterialTheme.typography.bodySmall, color = colors.ink3)
            ExpiryTag(expiry)
        }
    }
}

@Composable
private fun StockPill(product: Product) {
    val quantity = formatQuantity(product.stok)
    when {
        product.stokHabis -> StatusPill("Habis", PillTone.Critical, timbul = true)
        product.stokMenipis -> StatusPill("Sisa $quantity", PillTone.Warning, timbul = true)
        else -> StatusPill("Stok $quantity", PillTone.Positive, timbul = true)
    }
}

private fun highlightMatch(text: String, searchTerm: String, style: SpanStyle): AnnotatedString {
    val term = searchTerm.trim()
    val start = if (term.isEmpty()) -1 else text.indexOf(term, ignoreCase = true)
    if (start < 0) return AnnotatedString(text)
    val end = start + term.length
    return buildAnnotatedString {
        append(text.substring(0, start))
        withStyle(style) { append(text.substring(start, end)) }
        append(text.substring(end))
    }
}
