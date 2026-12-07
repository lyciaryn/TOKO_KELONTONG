package com.example.toko_kelontong.ui.stok

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.StokMasuk
import com.example.toko_kelontong.ui.catalog.photoUrl
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.InfoBox
import com.example.toko_kelontong.ui.components.LarisSelectField
import com.example.toko_kelontong.ui.components.LarisTextField
import com.example.toko_kelontong.ui.components.PrimaryButton
import com.example.toko_kelontong.ui.components.ScreenLayout
import com.example.toko_kelontong.ui.components.ScreenScrollColumn
import com.example.toko_kelontong.ui.components.SegmentOption
import com.example.toko_kelontong.ui.components.SegmentedControl
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.Thumbnail
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.theme.LarisDimens
import com.example.toko_kelontong.ui.theme.LarisTheme
import java.text.SimpleDateFormat
import java.util.Locale

/** Layar "Isi stok": per satuan atau per kemasan (dus, renteng), lalu riwayat isi stok produk ini. */
@Composable
fun IsiStokScreen(viewModel: IsiStokViewModel, onBack: () -> Unit, onSelesai: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CollectFormEvents(viewModel.events, onSuccess = onSelesai)

    ScreenLayout(
        title = "Isi stok",
        subtitle = state.produk.nama.ifEmpty { null },
        isSubtitleLoading = state.muat is UiState.Loading,
        onBack = onBack,
        modifier = Modifier.imePadding(),
    ) {
        when (val muat = state.muat) {
            UiState.Loading, UiState.Empty -> Kerangka()
            is UiState.Error -> ErrorState(muat.message, viewModel::muat)
            is UiState.Success -> Isi(state, viewModel)
        }
    }
}

@Composable
private fun ColumnScope.Kerangka() {
    val color = rememberSkeletonColor()
    ScreenScrollColumn(Modifier.weight(1f)) {
        SkeletonBlock(color, Modifier.fillMaxWidth().height(72.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(52.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(54.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(54.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(110.dp))
    }
}

@Composable
private fun ColumnScope.Isi(state: IsiStokUiState, viewModel: IsiStokViewModel) {
    val form = state.form
    val errors = state.errors
    val singkatan = state.satuan?.singkatan ?: "satuan"
    val namaKemasan = state.kemasan?.nama?.lowercase() ?: "kemasan"
    val keyboard = if (state.satuan?.bolehDesimal == true) KeyboardType.Decimal else KeyboardType.Number

    ScreenScrollColumn(Modifier.weight(1f)) {
        KartuProduk(state.produk)
        SegmentedControl(
            options = listOf(
                SegmentOption(CaraIsi.Satuan, "Per $singkatan"),
                SegmentOption(CaraIsi.Kemasan, "Per kemasan"),
            ),
            selected = form.cara,
            onSelect = viewModel::ubahCara,
        )

        if (form.perKemasan) {
            if (state.pilihanKemasan.isEmpty()) {
                InfoBox("Belum ada satuan kemasan seperti dus atau renteng. Tambahkan dulu di Kelola satuan.")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing)) {
                LarisSelectField(
                    label = "Kemasan",
                    options = state.pilihanKemasan,
                    selected = state.kemasan,
                    optionLabel = Satuan::nama,
                    onSelect = viewModel::ubahKemasan,
                    modifier = Modifier.weight(1f),
                    error = errors[KolomIsiStok.Kemasan],
                )
                LarisTextField(
                    label = "Jumlah $namaKemasan",
                    value = form.jumlahKemasan,
                    onValueChange = viewModel::ubahJumlahKemasan,
                    modifier = Modifier.weight(1f),
                    error = errors[KolomIsiStok.Jumlah],
                    placeholder = "1",
                    keyboardType = KeyboardType.Number,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LarisDimens.itemSpacing)) {
                LarisTextField(
                    label = "Isi per $namaKemasan",
                    value = form.isi,
                    onValueChange = viewModel::ubahIsi,
                    modifier = Modifier.weight(1f),
                    error = errors[KolomIsiStok.Isi],
                    placeholder = "mis. 24",
                    keyboardType = keyboard,
                    trailing = { Text(singkatan, Modifier.padding(end = 12.dp), color = LarisTheme.colors.ink3) },
                )
                LarisTextField(
                    label = "Harga per $namaKemasan",
                    value = form.hargaKemasan,
                    onValueChange = viewModel::ubahHarga,
                    modifier = Modifier.weight(1f),
                    error = errors[KolomIsiStok.Harga],
                    placeholder = "opsional",
                    prefix = "Rp ",
                    keyboardType = KeyboardType.Number,
                )
            }
        } else {
            LarisTextField(
                label = "Jumlah $singkatan yang datang",
                value = form.qty,
                onValueChange = viewModel::ubahQty,
                error = errors[KolomIsiStok.Qty],
                placeholder = "0",
                keyboardType = keyboard,
                trailing = {
                    Row {
                        IconButton(onClick = { viewModel.geserQty(-1) }) { Icon(Icons.Outlined.Remove, "Kurangi") }
                        IconButton(onClick = { viewModel.geserQty(1) }) { Icon(Icons.Outlined.Add, "Tambah") }
                    }
                },
            )
        }

        LarisTextField(
            label = "Dibeli di (opsional)",
            value = form.supplier,
            onValueChange = viewModel::ubahSupplier,
            error = errors[KolomIsiStok.Supplier],
            placeholder = "mis. Tri Wijaya, Pasar LA",
        )

        Ringkasan(state)
        CatatanHarga(state, viewModel::ubahPerbaruiHarga)
        Riwayat(state.riwayat, singkatan)
    }

    PrimaryButton(
        text = if (state.menyimpan) "Menyimpan..." else "Tambahkan ke stok",
        onClick = viewModel::simpan,
        enabled = !state.menyimpan,
        leadingIcon = if (state.menyimpan) null else Icons.Outlined.Check,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = LarisDimens.screenPadding, vertical = 12.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun KartuProduk(produk: Product) {
    val singkatan = produk.satuan?.singkatan.orEmpty()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Thumbnail(
            fallbackIcon = Icons.Outlined.Inventory2,
            toneKey = produk.category?.id ?: 0,
            imageUrl = produk.photoUrl(),
            size = 48.dp,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(produk.nama, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                "Stok sekarang ${formatQuantity(produk.stok)} $singkatan · min ${formatQuantity(produk.stokMinimum)} $singkatan" +
                    " · beli ${formatRupiah(produk.hargaBeli ?: 0.0)}/$singkatan",
                style = MaterialTheme.typography.bodySmall,
                color = LarisTheme.colors.ink3,
            )
        }
    }
}

/** Tiga angka: tambahan, stok jadi, dan total belanja (atau perkiraan modal kalau harga kemasan kosong). */
@Composable
private fun Ringkasan(state: IsiStokUiState) {
    val colors = LarisTheme.colors
    val form = state.form
    val produk = state.produk
    val singkatan = state.satuan?.singkatan.orEmpty()
    val tambahan = form.jumlahMasuk()
    val stokJadi = produk.stok + tambahan
    val adaHargaKemasan = form.perKemasan && form.hargaPerSatuan() != null

    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = colors.track, contentColor = colors.ink) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Angka(
                "Tambahan",
                "${formatQuantity(tambahan)} $singkatan",
                if (form.perKemasan && tambahan > 0) "${form.jumlahKemasan} ${state.kemasan?.singkatan.orEmpty()} × ${form.isi}" else null,
            )
            Angka(
                "Stok jadi",
                "${formatQuantity(stokJadi)} $singkatan",
                when {
                    tambahan <= 0 -> null
                    stokJadi > produk.stokMinimum -> "Aman di atas minimum"
                    else -> "Masih di bawah minimum"
                },
            )
            Angka(
                if (adaHargaKemasan) "Total belanja" else "Perkiraan modal",
                formatRupiah(form.totalBelanja(produk.hargaBeli ?: 0.0)),
                null,
            )
        }
    }
}

@Composable
private fun RowScope.Angka(label: String, nilai: String, keterangan: String?) {
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = LarisTheme.colors.ink2)
        Text(nilai, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        if (keterangan != null) {
            Text(keterangan, style = MaterialTheme.typography.labelSmall, color = LarisTheme.colors.ink3)
        }
    }
}

/**
 * Hanya untuk per kemasan. Tanpa harga: petunjuk. Harga per satuan sama: catatan hijau.
 * Berbeda: centang "Perbarui harga beli" beserta untung barunya (merah kalau jadi rugi).
 */
@Composable
private fun CatatanHarga(state: IsiStokUiState, onUbah: (Boolean) -> Unit) {
    val form = state.form
    if (!form.perKemasan) return
    val colors = LarisTheme.colors
    val produk = state.produk
    val singkatan = state.satuan?.singkatan ?: "satuan"
    val namaKemasan = state.kemasan?.nama?.lowercase() ?: "kemasan"
    val baru = form.hargaPerSatuan()
    val lama = produk.hargaBeli ?: 0.0
    val tebal = SpanStyle(fontWeight = FontWeight.ExtraBold)

    when {
        baru == null -> InfoBox("Isi harga per $namaKemasan supaya harga beli per $singkatan dihitung otomatis (harga kemasan ÷ isi).")
        baru == lama -> Catatan(
            buildAnnotatedString {
                append("Harga beli per $singkatan tetap ")
                withStyle(tebal) { append(formatRupiah(baru)) }
                append(".")
            },
            colors.sage,
            colors.onSage,
        )
        else -> {
            val untung = produk.hargaJual - baru
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(form.perbaruiHarga, role = Role.Checkbox, onValueChange = onUbah),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = form.perbaruiHarga,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = colors.ink, checkmarkColor = colors.accent),
                )
                Text(
                    buildAnnotatedString {
                        append("Perbarui harga beli produk: ")
                        withStyle(tebal) { append("${formatRupiah(lama)} → ${formatRupiah(baru)}") }
                        append(" per $singkatan. ")
                        if (untung < 0) {
                            withStyle(tebal.copy(color = colors.danger)) {
                                append("Harga jual ${formatRupiah(produk.hargaJual)} jadi di bawah modal.")
                            }
                        } else {
                            append("Untung jadi ${formatRupiah(untung)} per $singkatan.")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun Catatan(text: AnnotatedString, latar: Color, isi: Color) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = latar, contentColor = isi) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(17.dp))
            Text(text, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
        }
    }
}

/** "7 Des · 2 dus × 24 · Tri Wijaya        +48 · Rp2.625/pcs" */
@Composable
private fun Riwayat(riwayat: List<StokMasuk>, singkatan: String) {
    if (riwayat.isEmpty()) return
    val colors = LarisTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Riwayat isi stok", style = MaterialTheme.typography.labelMedium, color = colors.ink2)
        riwayat.forEachIndexed { i, baris ->
            if (i > 0) HorizontalDivider(color = colors.line)
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                val rincian = baris.kemasan?.let { "${it.jumlah} ${it.singkatan.orEmpty()} × ${formatQuantity(it.isi)}" }
                    ?: "${formatQuantity(baris.qtyMasuk)} $singkatan"
                Text(
                    listOfNotNull(tanggalSingkat(baris.waktu), rincian, baris.namaSupplier).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink2,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "+${formatQuantity(baris.qtyMasuk)} · ${formatRupiah(baris.hargaBeliSatuan)}/$singkatan",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }
    }
}

private fun tanggalSingkat(iso: String): String? = runCatching {
    val waktu = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso)!!
    SimpleDateFormat("d MMM", Locale.forLanguageTag("id-ID")).format(waktu)
}.getOrNull()
