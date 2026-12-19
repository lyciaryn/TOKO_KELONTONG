package com.example.toko_kelontong.ui.catalog

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.model.JumlahStatus
import com.example.toko_kelontong.data.repository.ProductSort
import com.example.toko_kelontong.data.repository.StatusStok
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.components.FieldLink
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LarisPegas
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.warnaKategori
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme
import com.example.toko_kelontong.ui.theme.softShadow

/** Label urutan di sheet dan di baris ringkasan ("urut harga termurah"). */
internal val ProductSort.label: String
    get() = when (this) {
        ProductSort.HargaNaik -> "Harga termurah"
        ProductSort.HargaTurun -> "Harga termahal"
        ProductSort.StokSedikit -> "Stok paling sedikit"
        else -> "Nama A–Z"
    }

private val urutanProduk = listOf(ProductSort.Name, ProductSort.HargaNaik, ProductSort.HargaTurun, ProductSort.StokSedikit)

private fun JumlahStatus.untuk(status: StatusStok) = when (status) {
    StatusStok.Semua -> semua
    StatusStok.Menipis -> menipis
    StatusStok.Habis -> habis
    StatusStok.Kedaluwarsa -> kedaluwarsa
}

/**
 * Sheet "Filter & urutkan" halaman Produk: kategori (kartu 2 kolom), status stok (chip dengan
 * jumlah), dan urutan (radio). Pilihan baru dipakai setelah tombol "Tampilkan N produk".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LembarFilterProduk(
    draft: DraftFilter,
    categories: CategoryList?,
    canManage: Boolean,
    onChange: (DraftFilter) -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
    onKelolaKategori: () -> Unit,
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
            Text("Filter & urutkan", style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp))
            Text("Atur produk yang tampil di daftar.", style = MaterialTheme.typography.bodyMedium, color = colors.ink2)
        }

        Bagian("Kategori", aksi = if (canManage) ({ FieldLink("Kelola kategori", onKelolaKategori, LarisIcons.Edit) }) else null) {
            val semua = categories?.totalProduk ?: 0
            val pilihan = listOf(Triple<Int?, String, Int>(null, "Semua kategori", semua)) +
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

        Bagian("Status stok") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusStok.entries.forEach { status ->
                    ChipPilihan(
                        label = status.label,
                        jumlah = draft.jumlahStatus?.untuk(status),
                        terpilih = draft.status == status,
                        onClick = { onChange(draft.copy(status = status)) },
                    )
                }
            }
        }

        Bagian("Urutkan") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .softShadow(RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.card)
                    .padding(horizontal = 14.dp, vertical = 2.dp),
            ) {
                urutanProduk.forEachIndexed { i, urut ->
                    if (i > 0) HorizontalDivider(color = colors.line, thickness = 1.dp)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .selectable(draft.sort == urut, role = Role.RadioButton) { onChange(draft.copy(sort = urut)) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(urut.label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 14.5.sp), modifier = Modifier.weight(1f))
                        Radio(draft.sort == urut)
                    }
                }
            }
        }
    }
}

@Composable
internal fun Bagian(judul: String, aksi: (@Composable () -> Unit)? = null, isi: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                judul.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, letterSpacing = 1.sp),
                color = LarisTheme.colors.ink3,
                modifier = Modifier.weight(1f),
            )
            aksi?.invoke()
        }
        isi()
    }
}

@Composable
internal fun KartuKategori(
    nama: String,
    jumlah: Int,
    warna: Color,
    semua: Boolean,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** true = gaya form produk (".pfk"): latar kertas tanpa bayangan saat tidak dipilih. */
    datar: Boolean = false,
) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(17.dp)
    val kurangiGerak = rememberKurangiGerak()
    val centang by animateFloatAsState(if (terpilih) 1f else 0f, if (kurangiGerak) snap() else tween(300, easing = LarisPegas), label = "centang")
    Box(
        modifier
            .then(if (datar && !terpilih) Modifier else Modifier.softShadow(bentuk))
            .clip(bentuk)
            .background(if (datar && !terpilih) colors.paper else colors.card)
            .then(if (terpilih) Modifier.border(2.dp, colors.ink, bentuk) else Modifier)
            .selectable(terpilih, role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            Modifier.fillMaxHeight().padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val kotak = RoundedCornerShape(12.dp)
            Box(
                Modifier
                    .size(36.dp)
                    .clip(kotak)
                    .background(warna)
                    .innerShadow(kotak, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = 0.6f)))
                    .innerShadow(kotak, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color(0x14212121))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (semua) LarisIcons.Box else LarisIcons.Tagc, null, Modifier.size(17.dp), tint = Color(0xFF212121))
            }
            Column {
                Text(
                    nama,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 16.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("$jumlah produk", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold), color = colors.ink3)
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(7.dp)
                .size(18.dp)
                .scale(centang)
                .clip(CircleShape)
                .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(LarisIcons.Check, null, Modifier.size(12.dp), tint = colors.primaryIcon)
        }
    }
}

/** Chip pilihan tunggal dengan angka redup (".chip" + ".n"). */
@Composable
internal fun ChipPilihan(label: String, jumlah: Int?, terpilih: Boolean, onClick: () -> Unit) {
    val colors = LarisTheme.colors
    val bentuk = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .height(36.dp)
            .clip(bentuk)
            .background(if (terpilih) colors.ink else colors.card)
            .then(if (terpilih) Modifier else Modifier.border(1.5.dp, colors.line, bentuk))
            .selectable(terpilih, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        val isi = if (terpilih) colors.paper else colors.ink2
        Text(label, style = MaterialTheme.typography.labelMedium, color = isi)
        if (jumlah != null) Text(jumlah.toString(), style = MaterialTheme.typography.labelMedium, color = isi.copy(alpha = 0.5f))
    }
}

/** Bulatan radio (".radio"): cincin abu-abu, terisi gelap dengan titik saat dipilih. */
@Composable
internal fun Radio(terpilih: Boolean) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val titik by animateFloatAsState(if (terpilih) 1f else 0f, if (kurangiGerak) snap() else tween(300, easing = LarisPegas), label = "radio")
    Box(
        Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (terpilih) colors.primary else Color.Transparent)
            .then(if (terpilih) Modifier else Modifier.border(2.dp, colors.line, CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(10.dp)
                .graphicsLayer { scaleX = titik; scaleY = titik }
                .clip(CircleShape)
                .background(colors.primaryIcon),
        )
    }
}
