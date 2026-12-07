package com.example.toko_kelontong.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.theme.LarisTheme

/**
 * Kasir mengetuk produk di tab Produk: lihat detailnya, lalu bisa langsung memasukkannya ke keranjang.
 * Kasir tidak bisa mengubah produk, jadi lembar ini hanya untuk dibaca.
 */
@Composable
fun LembarDetailProduk(
    product: Product,
    menambahkan: Boolean,
    onTambah: () -> Unit,
    onDismiss: () -> Unit,
) {
    val satuan = product.satuan?.nama.orEmpty()
    val habis = product.stokHabis || product.stok <= 0
    LarisSheet(onDismiss = onDismiss) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Thumbnail(Icons.Outlined.Inventory2, toneKey = product.category?.id ?: 0, imageUrl = product.photoUrl(), size = 64.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(product.nama, style = MaterialTheme.typography.titleLarge)
                Text(
                    listOf(product.category?.nama ?: "Tanpa kategori", product.barcode?.takeIf { it.isNotBlank() } ?: "tanpa barcode")
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = LarisTheme.colors.ink3,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KotakNilai("Harga jual", "${formatRupiah(product.hargaJual)} / $satuan", Modifier.weight(1f))
            KotakNilai("Stok", "${formatQuantity(product.stok)} $satuan", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KotakNilai("Satuan", satuan.ifBlank { "-" }, Modifier.weight(1f))
            KotakNilai("Stok minimum", "${formatQuantity(product.stokMinimum)} $satuan", Modifier.weight(1f))
        }
        InfoBox("Hanya pemilik toko yang bisa mengubah harga dan stok produk.")
        PrimaryButton(
            text = when {
                habis -> "Stok habis"
                menambahkan -> "Menambahkan…"
                else -> "Tambah ke keranjang"
            },
            onClick = onTambah,
            enabled = !habis && !menambahkan,
            leadingIcon = Icons.Rounded.Add.takeIf { !habis },
        )
    }
}

@Composable
private fun KotakNilai(label: String, nilai: String, modifier: Modifier = Modifier) {
    Surface(modifier, shape = MaterialTheme.shapes.medium, color = LarisTheme.colors.card) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = LarisTheme.colors.ink3)
            Text(nilai, style = MaterialTheme.typography.titleSmall)
        }
    }
}
