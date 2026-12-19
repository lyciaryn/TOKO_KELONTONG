package com.example.toko_kelontong.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.repository.Ketersediaan
import com.example.toko_kelontong.data.repository.ProductSort
import com.example.toko_kelontong.ui.catalog.KartuKategori
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.components.warnaKategori
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

internal val Ketersediaan.label: String
    get() = when (this) {
        Ketersediaan.Semua -> "Semua"
        Ketersediaan.BisaDijual -> "Bisa dijual"
        Ketersediaan.DiKeranjang -> "Di keranjang"
    }

private val Ketersediaan.keterangan: String
    get() = when (this) {
        Ketersediaan.Semua -> "Produk habis tetap tampil, tapi tidak bisa dipilih."
        Ketersediaan.BisaDijual -> "Sembunyikan stok habis dan yang sudah semua di keranjang."
        Ketersediaan.DiKeranjang -> "Hanya produk yang sudah dipilih, untuk cek ulang."
    }

/** Urutan di layar kasir: label + keterangan kecil. */
internal val ProductSort.labelKasir: Pair<String, String>
    get() = when (this) {
        ProductSort.Terlaris -> "Terlaris" to "30 hari terakhir"
        ProductSort.HargaNaik -> "Termurah" to "Harga naik"
        ProductSort.HargaTurun -> "Termahal" to "Harga turun"
        else -> "Nama" to "A sampai Z"
    }

private val urutanKasir = listOf(ProductSort.Terlaris, ProductSort.Name, ProductSort.HargaNaik, ProductSort.HargaTurun)

/**
 * Sheet "Atur layar kasir": 1 kategori, 2 ketersediaan, 3 urutan, 4 ukuran kartu.
 * Sama seperti sheet filter Produk, pilihan baru dipakai setelah "Tampilkan N produk".
 */
@Composable
fun LembarAturKasir(
    draft: DraftKasir,
    categories: CategoryList?,
    onChange: (DraftKasir) -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LarisTheme.colors
    LarisSheet(
        onDismiss = onDismiss,
        footer = {
            GhostButton("Atur ulang", onReset, Modifier.weight(1f))
            val n = draft.jumlah
            PrimaryButton(
                text = when {
                    n == null -> "Menghitung…"
                    n == 0 -> "Tidak ada produk"
                    else -> "Tampilkan $n produk"
                },
                onClick = onApply,
                enabled = n != null && n > 0,
                modifier = Modifier.weight(1.6f),
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Atur layar kasir", style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp))
            Text("Pilih produk yang tampil, urutannya, dan ukuran kartu.", style = MaterialTheme.typography.bodyMedium, color = colors.ink2)
        }

        BagianBernomor(1, "Kategori") {
            val pilihan = listOf(Triple<Int?, String, Int>(null, "Semua kategori", categories?.totalProduk ?: 0)) +
                categories?.data.orEmpty().map { Triple(it.id, it.nama, it.jumlahProduk) }
            pilihan.chunked(2).forEach { baris ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    baris.forEach { (id, nama, jumlah) ->
                        KartuKategori(
                            nama = nama,
                            jumlah = jumlah,
                            warna = if (id == null) colors.mist else warnaKategori(id),
                            semua = id == null,
                            terpilih = draft.categoryId == id,
                            onClick = { onChange(draft.copy(categoryId = id)) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    if (baris.size == 1) Box(Modifier.weight(1f))
                }
            }
        }

        BagianBernomor(2, "Ketersediaan") {
            SegmentedControl(
                options = Ketersediaan.entries.map { SegmentOption(it, it.label) },
                selected = draft.ketersediaan,
                onSelect = { onChange(draft.copy(ketersediaan = it)) },
            )
            Text(draft.ketersediaan.keterangan, style = MaterialTheme.typography.bodySmall, color = colors.ink3)
        }

        BagianBernomor(3, "Urutkan") {
            urutanKasir.chunked(2).forEach { baris ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    baris.forEach { urut ->
                        PilihanUrut(urut, draft.urut == urut, Modifier.weight(1f).fillMaxHeight()) { onChange(draft.copy(urut = urut)) }
                    }
                }
            }
        }

        BagianBernomor(4, "Ukuran kartu") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PilihanUkuran("Besar", "2 kolom, info stok lengkap", kolom = 2, kotak = 4, terpilih = !draft.ringkas, Modifier.weight(1f)) {
                    onChange(draft.copy(ringkas = false))
                }
                PilihanUkuran("Ringkas", "3 kolom, muat lebih banyak", kolom = 3, kotak = 9, terpilih = draft.ringkas, Modifier.weight(1f)) {
                    onChange(draft.copy(ringkas = true))
                }
            }
        }
    }
}

@Composable
private fun BagianBernomor(nomor: Int, judul: String, isi: @Composable () -> Unit) {
    val colors = LarisTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(20.dp).clip(RoundedCornerShape(7.dp)).background(colors.primary), contentAlignment = Alignment.Center) {
                Text("$nomor", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = colors.primaryIcon)
            }
            Text(judul.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, letterSpacing = 1.sp), color = colors.ink3)
        }
        isi()
    }
}

/** Kartu urutan (".kf-so"): kotak simbol + label + keterangan, bingkai gelap saat dipilih. */
@Composable
private fun PilihanUrut(urut: ProductSort, terpilih: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(17.dp)
    val (label, ket) = urut.labelKasir
    Row(
        modifier
            .softShadow(bentuk)
            .clip(bentuk)
            .background(colors.card)
            .then(if (terpilih) Modifier.border(2.dp, colors.ink, bentuk) else Modifier)
            .selectable(terpilih, role = Role.RadioButton, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (terpilih) colors.accent else colors.paper),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val isi = if (terpilih) Color(0xFF212121) else colors.ink
            val gaya = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Black)
            when (urut) {
                ProductSort.Terlaris -> Icon(LarisIcons.Trend, null, Modifier.size(18.dp), tint = isi)
                ProductSort.Name -> Text("A–Z", style = gaya, color = isi)
                else -> {
                    Text("Rp", style = gaya, color = isi)
                    Icon(
                        LarisIcons.ChevD, null,
                        Modifier.size(13.dp).graphicsLayer { if (urut == ProductSort.HargaTurun) rotationZ = 180f },
                        tint = isi,
                    )
                }
            }
        }
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold))
            Text(ket, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold), color = colors.ink3)
        }
    }
}

/** Kartu ukuran (".kf-vw"): gambar mini grid 2 atau 3 kolom, lime saat dipilih. */
@Composable
private fun PilihanUkuran(
    label: String,
    ket: String,
    kolom: Int,
    kotak: Int,
    terpilih: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(17.dp)
    Column(
        modifier
            .softShadow(bentuk)
            .clip(bentuk)
            .background(colors.card)
            .then(if (terpilih) Modifier.border(2.dp, colors.ink, bentuk) else Modifier)
            .selectable(terpilih, role = Role.RadioButton, onClick = onClick)
            .padding(10.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.paper)
                .padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            (0 until kotak).chunked(kolom).forEach { baris ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    baris.forEach { _ ->
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(bottom = 2.dp)
                                .background(colors.kartuPijakan, RoundedCornerShape(5.dp))
                                .padding(bottom = 2.dp)
                                .background(if (terpilih) colors.accent else colors.kartuAtas, RoundedCornerShape(5.dp)),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold))
        Text(ket, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold), color = colors.ink3)
    }
}
