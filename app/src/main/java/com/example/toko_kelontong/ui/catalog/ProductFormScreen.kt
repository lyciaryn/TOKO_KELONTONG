package com.example.toko_kelontong.ui.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.toko_kelontong.ui.auth.JudulJumbo
import com.example.toko_kelontong.ui.auth.TendaAtas
import com.example.toko_kelontong.ui.auth.TombolJumbo
import com.example.toko_kelontong.ui.common.CollectFormEvents
import com.example.toko_kelontong.ui.common.ImagePickResult
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.rememberImagePicker
import com.example.toko_kelontong.ui.common.rememberKurangiGerak
import com.example.toko_kelontong.ui.common.toNumberOrNull
import com.example.toko_kelontong.ui.components.DangerButton
import com.example.toko_kelontong.ui.components.ErrorState
import com.example.toko_kelontong.ui.components.FieldError
import com.example.toko_kelontong.ui.components.FieldLink
import com.example.toko_kelontong.ui.components.GhostButton
import com.example.toko_kelontong.ui.components.LarisDateField
import com.example.toko_kelontong.ui.components.LarisEase
import com.example.toko_kelontong.ui.components.LarisSheet
import com.example.toko_kelontong.ui.components.LocalToast
import com.example.toko_kelontong.ui.components.SheetActions
import com.example.toko_kelontong.ui.components.SheetHeading
import com.example.toko_kelontong.ui.components.SheetIcon
import com.example.toko_kelontong.ui.components.SkeletonBlock
import com.example.toko_kelontong.ui.components.SquareIconButton
import com.example.toko_kelontong.ui.components.TombolGeser
import com.example.toko_kelontong.ui.components.rememberSkeletonColor
import com.example.toko_kelontong.ui.components.warnaKategori
import com.example.toko_kelontong.ui.stok.RiwayatIsiStok
import com.example.toko_kelontong.ui.theme.LarisIcons
import com.example.toko_kelontong.ui.theme.LarisTheme

/**
 * Form tambah dan ubah produk bergaya "Jumbo" 6 langkah: Nama & foto, Rak, Harga, Stok,
 * Ekstra, Cek & simpan. Tenda di atas terisi sedikit demi sedikit tiap langkah, dan kartu
 * pratinjau 3D di kanan judul langsung mengikuti isian. Mode ubah membuka ringkasan
 * (langkah 6) lebih dulu; dari sana tiap bagian bisa diketuk untuk diubah.
 */
@Composable
fun ProductFormScreen(
    viewModel: ProductFormViewModel,
    onBack: () -> Unit,
    onFinished: () -> Unit,
    onManageCategories: () -> Unit,
    onManageUnits: () -> Unit,
    onIsiStok: (id: Int) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Event sukses hanya dari hapus produk: form langsung ditutup.
    CollectFormEvents(viewModel.events, onSuccess = onFinished)

    val selesai = state.selesai
    if (selesai != null) {
        LayarSukses(state, selesai, onLihat = onFinished, onLagi = viewModel::ulang.takeIf { !viewModel.isEditing })
        return
    }
    BackHandler { if (!viewModel.mundur()) onBack() }

    Column(
        Modifier
            .fillMaxSize()
            .background(LarisTheme.colors.paper)
            .imePadding(),
    ) {
        when (val options = state.options) {
            UiState.Loading, UiState.Empty -> KerangkaForm()
            is UiState.Error -> ErrorState(options.message, viewModel::load)
            is UiState.Success -> FormLangkah(state, options.data, viewModel, onBack, onManageCategories, onManageUnits, onIsiStok)
        }
    }
}

@Composable
private fun ColumnScope.KerangkaForm() {
    val color = rememberSkeletonColor()
    TendaAtas(terisi = 0f, denganBendera = false)
    Column(Modifier.weight(1f).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SkeletonBlock(color, Modifier.fillMaxWidth().height(44.dp))
        SkeletonBlock(color, Modifier.width(200.dp).height(80.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(60.dp))
        SkeletonBlock(color, Modifier.fillMaxWidth().height(150.dp))
    }
}

@Composable
private fun ColumnScope.FormLangkah(
    state: ProductFormState,
    options: FormOptions,
    viewModel: ProductFormViewModel,
    onBack: () -> Unit,
    onManageCategories: () -> Unit,
    onManageUnits: () -> Unit,
    onIsiStok: (id: Int) -> Unit,
) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    val form = state.form
    val n = state.langkah
    val modeUbah = viewModel.isEditing
    val unit = options.units.firstOrNull { it.id == form.unitId }
    val satuan = unit?.singkatan ?: "pcs"
    val kategori = options.categories.firstOrNull { it.id == form.categoryId }
    var hapus by rememberSaveable { mutableStateOf(false) }

    val terisi by animateFloatAsState(
        garisTendaTerisi(n).toFloat(),
        if (kurangiGerak) snap() else tween(550, easing = LarisEase),
        label = "tenda",
    )
    // Kartu pratinjau meletup kecil setiap ganti langkah atau rak.
    var letupan by remember { mutableIntStateOf(-1) }
    LaunchedEffect(n, form.categoryId, form.unitId) { letupan++ }

    val stokAngka = form.stock.toNumberOrNull()
    val pratinjau = IsiPratinjau(
        nama = form.name.trim(),
        harga = form.sellPrice.toNumberOrNull(),
        stok = when {
            form.stock.isBlank() || stokAngka == null -> "Stok belum diisi"
            stokAngka <= 0 -> "Stok habis"
            else -> "Stok ${formatQuantity(stokAngka)} $satuan"
        },
        stokRendah = stokAngka != null && stokAngka <= (form.minStock.toNumberOrNull() ?: 5.0),
        kategori = kategori?.nama,
        warna = warnaKategori(kategori?.id),
        foto = state.photo.model,
    )
    val judul = if (n == JUMLAH_LANGKAH_PRODUK && modeUbah && state.berubah.isEmpty()) {
        "Mau ubah\napa?" to "apa?"
    } else LANGKAH_PRODUK[n - 1].let { it.judul to it.sorot }

    BoxWithConstraints(Modifier.weight(1f)) {
        val tinggiLayar = maxHeight
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // ---------- Kepala: tenda, tombol, penanda langkah, judul + pratinjau ----------
            Box(
                Modifier
                    .zIndex(1f)
                    // Kartu pratinjau menjorok 74dp ke kartu form di bawahnya.
                    .layout { ukur, batas ->
                        val p = ukur.measure(batas)
                        layout(p.width, p.height - 74.dp.roundToPx()) { p.place(0, 0) }
                    },
            ) {
                TendaAtas(terisi = terisi, denganBendera = false)
                Column(Modifier.padding(start = 22.dp, end = 22.dp, top = 92.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val tutup = n == 1 || (modeUbah && n == JUMLAH_LANGKAH_PRODUK)
                        SquareIconButton(
                            if (tutup) LarisIcons.X else LarisIcons.ChevL,
                            when {
                                tutup -> "Tutup form"
                                modeUbah -> "Kembali ke ringkasan"
                                else -> "Langkah sebelumnya"
                            },
                            onClick = { if (!viewModel.mundur()) onBack() },
                        )
                        PenandaLangkah(n, state.maksLangkah, modeUbah, viewModel::keLangkah, Modifier.weight(1f))
                        if (modeUbah) {
                            SquareIconButton(LarisIcons.Trash, "Hapus produk", { hapus = true }, danger = true)
                        } else {
                            Spacer(Modifier.size(44.dp))
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AnimatedContent(
                            targetState = judul,
                            transitionSpec = { masukLangkah(kurangiGerak, maju = true) },
                            modifier = Modifier.weight(1f).padding(bottom = 84.dp),
                            label = "judul",
                        ) { (teks, sorot) ->
                            JudulJumbo(teks, ukuran = 36.sp, sorot = sorot)
                        }
                        KartuPratinjau(pratinjau, letupan = letupan, modifier = Modifier.padding(end = 2.dp))
                    }
                }
            }

            // ---------- Kartu form ----------
            val bentuk = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = tinggiLayar - 230.dp)
                    .dropShadow(bentuk, Shadow(radius = 40.dp, spread = (-26).dp, offset = DpOffset(0.dp, (-18).dp), color = Color(0x59212121)))
                    .clip(bentuk)
                    .background(colors.card)
                    .padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 24.dp),
            ) {
                Column(Modifier.padding(end = 150.dp).heightIn(min = 30.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "LANGKAH $n DARI $JUMLAH_LANGKAH_PRODUK · ${LANGKAH_PRODUK[n - 1].label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, letterSpacing = 1.sp),
                        color = colors.ink3,
                    )
                    if (n == 5 && !modeUbah) {
                        Text("Boleh dilewati", style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = colors.ink3)
                    }
                }
                Spacer(Modifier.height(18.dp))
                var sebelumnya by remember { mutableIntStateOf(n) }
                val maju = n >= sebelumnya
                LaunchedEffect(n) { sebelumnya = n }
                AnimatedContent(
                    targetState = n,
                    transitionSpec = { masukLangkah(kurangiGerak, maju) },
                    label = "isi langkah",
                ) { langkah ->
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        IsiLangkah(langkah, state, options, viewModel, satuan, onManageCategories, onManageUnits, onIsiStok)
                    }
                }
            }
        }
    }

    // ---------- Tombol bawah ----------
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.card)
            .navigationBarsPadding()
            .padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 12.dp),
    ) {
        if (n == JUMLAH_LANGKAH_PRODUK) {
            val berubah = state.berubah.size
            TombolGeser(
                label = if (modeUbah) "Geser untuk simpan" else "Geser untuk tambah",
                sub = if (modeUbah) {
                    if (berubah > 0) "$berubah bagian diubah" else "Belum ada yang diubah"
                } else {
                    "${form.name.trim()} · ${formatRupiah(form.sellPrice.toNumberOrNull() ?: 0.0)}"
                },
                onKonfirmasi = viewModel::save,
                deskripsi = if (modeUbah) "Simpan perubahan" else "Simpan produk",
                sibuk = state.saving,
            )
        } else {
            val kosongEkstra = form.expiry.isBlank() && form.barcode.isBlank()
            TombolJumbo(
                teks = when {
                    modeUbah -> "Kembali ke ringkasan"
                    n == 5 && kosongEkstra -> "Lewati"
                    n == 5 -> "Lihat ringkasan"
                    else -> "Lanjut"
                },
                onClick = viewModel::lanjut,
                ikon = if (modeUbah) LarisIcons.Check else LarisIcons.ChevR,
            )
        }
    }

    if (hapus) {
        LarisSheet(onDismiss = { hapus = false }) {
            SheetIcon(LarisIcons.Trash)
            SheetHeading(
                "Hapus ${state.original?.nama.orEmpty()}?",
                "Produk disembunyikan dari daftar. Riwayat transaksi tetap tersimpan.",
            )
            SheetActions {
                GhostButton("Batal", { hapus = false }, Modifier.weight(1f), enabled = !state.saving)
                DangerButton(
                    text = if (state.saving) "Menghapus..." else "Hapus",
                    onClick = viewModel::delete,
                    modifier = Modifier.weight(1f),
                    enabled = !state.saving,
                )
            }
        }
    }
}

/** Langkah berikutnya masuk 28dp dari kanan sambil memudar, langkah sebelumnya dari kiri. */
private fun masukLangkah(kurangiGerak: Boolean, maju: Boolean) =
    if (kurangiGerak) {
        fadeIn(snap()) togetherWith fadeOut(snap())
    } else {
        (slideInHorizontally(tween(450, easing = LarisEase)) { lebar -> if (maju) lebar / 14 else -lebar / 14 } + fadeIn(tween(450))) togetherWith
            fadeOut(tween(150))
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IsiLangkah(
    n: Int,
    state: ProductFormState,
    options: FormOptions,
    viewModel: ProductFormViewModel,
    satuan: String,
    onManageCategories: () -> Unit,
    onManageUnits: () -> Unit,
    onIsiStok: (id: Int) -> Unit,
) {
    val colors = LarisTheme.colors
    val form = state.form
    val errors = state.errors
    val toast = LocalToast.current
    var scan by rememberSaveable { mutableStateOf(false) }
    val pilihFoto = rememberImagePicker { result ->
        when (result) {
            is ImagePickResult.Picked -> viewModel.onPhotoPicked(result.image)
            is ImagePickResult.Rejected -> viewModel.onPhotoRejected(result.reason)
        }
    }
    fun petunjuk(teks: String) = AnnotatedString(teks)

    when (n) {
        1 -> {
            KolomForm(
                label = "Nama produk",
                value = form.name,
                onValueChange = viewModel::onNameChange,
                placeholder = "mis. Gula Pasir 1 kg",
                error = errors[ProductField.Name],
                hint = petunjuk("Tulis seperti di kemasan, lengkap dengan ukurannya."),
            )
            UnggahFoto(state.photo.model, pilihFoto, viewModel::onPhotoRemoved, errors[ProductField.Photo])
        }
        2 -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Kategori", style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold), modifier = Modifier.weight(1f))
                    FieldLink("Kelola kategori", onManageCategories, LarisIcons.Edit)
                }
                options.categories.sortedBy { it.nama.lowercase() }.chunked(2).forEach { baris ->
                    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        baris.forEach { c ->
                            KartuKategori(
                                nama = c.nama,
                                jumlah = c.jumlahProduk,
                                warna = warnaKategori(c.id),
                                semua = false,
                                terpilih = form.categoryId == c.id,
                                onClick = { viewModel.onCategoryChange(c.id) },
                                datar = true,
                                modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 58.dp),
                            )
                        }
                        if (baris.size == 1) Box(Modifier.weight(1f))
                    }
                }
                errors[ProductField.Category]?.let { FieldError(it) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Dijual per", style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold), modifier = Modifier.weight(1f))
                    FieldLink("Kelola satuan", onManageUnits, LarisIcons.Edit)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.units.sortedBy { it.nama.lowercase() }.forEach { u ->
                        val dipilih = form.unitId == u.id
                        Row(
                            Modifier
                                .height(44.dp)
                                .then(if (dipilih) Modifier.dropShadow(RoundedCornerShape(14.dp), Shadow(radius = 14.dp, spread = (-8).dp, offset = DpOffset(0.dp, 6.dp), color = Color(0x8C212121))) else Modifier)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (dipilih) colors.ink else colors.paper)
                                .selectable(dipilih, role = Role.RadioButton) { viewModel.onUnitChange(u) }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val warna = if (dipilih) colors.paper else colors.ink
                            Text(u.nama, style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp), color = warna)
                            if (u.bolehDesimal) {
                                Text("desimal", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp), color = warna.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
                val unit = options.units.firstOrNull { it.id == form.unitId }
                errors[ProductField.Unit]?.let { FieldError(it) } ?: Text(
                    buildAnnotatedString {
                        append("Harga, stok, dan stok minimum dihitung per ")
                        withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.ExtraBold)) { append(unit?.nama ?: satuan) }
                        append(".")
                        if (unit?.bolehDesimal == true) append(" Satuan ini boleh desimal, mis. 0,5.")
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink3,
                )
            }
        }
        3 -> {
            KolomForm(
                label = "Harga beli per $satuan",
                value = form.buyPrice,
                onValueChange = viewModel::onBuyPriceChange,
                placeholder = "0",
                awalan = "Rp",
                error = errors[ProductField.BuyPrice],
                hint = petunjuk("Modal dari supplier, tidak tampil di kasir."),
                keyboardType = KeyboardType.Number,
            )
            KolomForm(
                label = "Harga jual per $satuan",
                value = form.sellPrice,
                onValueChange = viewModel::onSellPriceChange,
                placeholder = "0",
                awalan = "Rp",
                error = errors[ProductField.SellPrice],
                keyboardType = KeyboardType.Number,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pasang untung cepat", style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val beli = form.buyPrice.toNumberOrNull()
                    val jual = form.sellPrice.toNumberOrNull()
                    listOf(10, 15, 20, 25).forEach { persen ->
                        val aktif = beli != null && beli > 0 && jual != null && hargaDenganUntung(beli, persen).toDouble() == jual
                        Box(
                            Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (aktif) colors.accent else colors.paper)
                                .clickable(role = Role.Button, onClickLabel = "Untung $persen persen") { viewModel.pasangUntung(persen) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("+$persen%", style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = if (aktif) Color(0xFF212121) else colors.ink)
                        }
                    }
                }
            }
            GrafikHarga(form.buyPrice, form.sellPrice, satuan)
        }
        4 -> {
            val produk = state.original
            KolomForm(
                label = if (produk != null) "Stok sekarang" else "Stok awal",
                value = form.stock,
                onValueChange = viewModel::onStockChange,
                placeholder = "0",
                error = errors[ProductField.Stock],
                keyboardType = KeyboardType.Decimal,
                akhiran = { AkhiranStok(satuan, { viewModel.ubahStok(false, -1) }, { viewModel.ubahStok(false, 1) }) },
                hint = petunjuk("Jumlah barang yang ada di toko hari ini.").takeIf { produk == null },
                hintKonten = produk?.let { p -> { FieldLink("+ Isi stok dari supplier", { onIsiStok(p.id) }) } },
            )
            KolomForm(
                label = "Stok minimum",
                value = form.minStock,
                onValueChange = viewModel::onMinStockChange,
                placeholder = ProductForm.DEFAULT_MIN_STOCK,
                error = errors[ProductField.MinStock],
                keyboardType = KeyboardType.Decimal,
                akhiran = { AkhiranStok(satuan, { viewModel.ubahStok(true, -1) }, { viewModel.ubahStok(true, 1) }) },
                hint = petunjuk("Kalau stok sampai angka ini, muncul alert stok menipis."),
            )
            GrafikStok(form.stock, form.minStock, satuan)
            if (produk != null) RiwayatIsiStok(state.riwayatStok, produk.satuan?.singkatan.orEmpty())
        }
        5 -> {
            LarisDateField(
                label = "Tanggal kedaluwarsa (opsional)",
                isoDate = form.expiry,
                onChange = viewModel::onExpiryChange,
                placeholder = "dd/mm/yyyy",
                error = errors[ProductField.Expiry],
                hint = "Pemilik dan kasir diberi tahu 7 hari sebelumnya.",
            )
            KolomForm(
                label = "Barcode",
                labelEkstra = { LabelOpsional() },
                value = form.barcode,
                onValueChange = viewModel::onBarcodeChange,
                placeholder = "13 digit EAN",
                error = errors[ProductField.Barcode],
                keyboardType = KeyboardType.Number,
                akhiran = { ScanButton { scan = true } },
                hint = petunjuk("Supaya kasir cukup scan kemasan untuk menambah ke keranjang."),
            )
        }
        else -> Ringkasan(barisRingkasan(state, options, satuan), state.berubah, viewModel.isEditing, viewModel::keLangkah)
    }

    if (scan) {
        BarcodeScanSheet(
            onDismiss = { scan = false },
            onDetected = { code ->
                scan = false
                viewModel.onBarcodeChange(code)
                toast.tampilkan("Barcode terisi dari hasil scan")
            },
        )
    }
}

private fun barisRingkasan(state: ProductFormState, options: FormOptions, satuan: String): List<BarisRingkasan> {
    val f = state.form
    val beli = f.buyPrice.toNumberOrNull() ?: 0.0
    val jual = f.sellPrice.toNumberOrNull() ?: 0.0
    val untung = jual - beli
    val kategori = options.categories.firstOrNull { it.id == f.categoryId }?.nama ?: "–"
    return listOf(
        BarisRingkasan(
            1, LarisIcons.Tag, "Nama & foto", f.name.trim(),
            if (state.photo.model != null) "Dengan foto produk" else "Tanpa foto, pakai kotak warna kategori",
        ),
        BarisRingkasan(2, LarisIcons.Tagc, "Rak", kategori, "Dijual per $satuan"),
        BarisRingkasan(
            3, LarisIcons.Wallet, "Harga", "${formatRupiah(jual)} / $satuan",
            "Modal ${formatRupiah(beli)} · untung ${formatRupiah(untung)}" + if (beli > 0) " (${Math.round(untung / beli * 100)}%)" else "",
        ),
        BarisRingkasan(
            4, LarisIcons.Box, "Stok", "${formatQuantity(f.stock.toNumberOrNull() ?: 0.0)} $satuan",
            "Alert menipis di ${formatQuantity(f.minStock.toNumberOrNull() ?: 0.0)} $satuan",
        ),
        BarisRingkasan(
            5, LarisIcons.Calendar, "Ekstra",
            if (f.expiry.isNotBlank()) "Kedaluwarsa ${tanggalPendek(f.expiry)}" else "Tanpa tanggal kedaluwarsa",
            if (f.barcode.isNotBlank()) "Barcode ${f.barcode}" else "Tanpa barcode",
        ),
    )
}

private val BULAN = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

/** "2026-12-21" -> "21 Des 2026". */
private fun tanggalPendek(iso: String): String {
    val bagian = iso.take(10).split("-")
    val bulan = bagian.getOrNull(1)?.toIntOrNull()?.let { BULAN.getOrNull(it - 1) } ?: return iso
    return "${bagian[2].trimStart('0')} $bulan ${bagian[0]}"
}

/**
 * Layar sukses (".pf-done"): tenda + bendera, judul "<nama> sudah di rak!", lalu kartu produk
 * jatuh dari atas ke papan rak dengan percikan konfeti.
 */
@Composable
private fun LayarSukses(state: ProductFormState, hasil: HasilSimpan, onLihat: () -> Unit, onLagi: (() -> Unit)?) {
    val colors = LarisTheme.colors
    val kurangiGerak = rememberKurangiGerak()
    BackHandler(onBack = onLihat)
    val jatuh = remember { Animatable(if (kurangiGerak) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!kurangiGerak) jatuh.animateTo(1f, tween(900, delayMillis = 200, easing = CubicBezierEasing(0.34f, 1.45f, 0.64f, 1f)))
    }
    val form = state.form
    val kategori = (state.options as? UiState.Success)?.data?.categories?.firstOrNull { it.id == form.categoryId }
    val satuan = (state.options as? UiState.Success)?.data?.units?.firstOrNull { it.id == form.unitId }?.singkatan ?: "pcs"
    val stok = form.stock.toNumberOrNull() ?: 0.0
    val isi = IsiPratinjau(
        nama = hasil.nama,
        harga = form.sellPrice.toNumberOrNull(),
        stok = if (stok <= 0) "Stok habis" else "Stok ${formatQuantity(stok)} $satuan",
        stokRendah = stok <= (form.minStock.toNumberOrNull() ?: 5.0),
        kategori = kategori?.nama,
        warna = warnaKategori(kategori?.id),
        foto = state.photo.model,
    )
    Column(Modifier.fillMaxSize().background(colors.paper)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            TendaAtas()
            Column(Modifier.padding(start = 22.dp, end = 22.dp, top = 6.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (hasil.baru) {
                    JudulJumbo("${hasil.nama}\nsudah di rak!", ukuran = if (hasil.nama.length > 13) 40.sp else 54.sp, sorot = "sudah di rak!")
                    Text(
                        "Produk baru langsung muncul di daftar produk dan layar kasir, siap dijual.",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
                        color = colors.ink2,
                    )
                } else {
                    JudulJumbo("Perubahan\ntersimpan!", sorot = "tersimpan!")
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.ExtraBold)) { append(hasil.nama) }
                            append(" sudah diperbarui. Layar kasir langsung memakai data terbaru.")
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
                        color = colors.ink2,
                    )
                }
            }
            Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 30.dp), contentAlignment = Alignment.TopCenter) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.graphicsLayer {
                            val p = jatuh.value
                            translationY = -240.dp.toPx() * (1 - p)
                            rotationZ = -24f * (1 - p)
                            val s = 0.7f + 0.3f * p
                            scaleX = s
                            scaleY = s
                            alpha = (p / 0.6f).coerceIn(0f, 1f)
                        },
                    ) {
                        KartuPratinjau(isi, lebar = 164.dp, tinggiPanggung = 112.dp, ukuranKotak = 80.dp, miring = -3f)
                    }
                    PapanRak(Modifier.padding(start = 10.dp, end = 10.dp, top = 6.dp))
                }
                Percikan(Modifier.padding(top = 120.dp))
            }
        }
        Column(
            Modifier.navigationBarsPadding().padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TombolJumbo("Lihat daftar produk", onClick = onLihat)
            if (onLagi != null) GhostButton("Tambah produk lain", onLagi, leadingIcon = LarisIcons.Plus)
        }
    }
}

@Composable
private fun ScanButton(onClick: () -> Unit) {
    val colors = LarisTheme.colors
    Surface(
        onClick = onClick,
        modifier = Modifier.height(42.dp),
        shape = RoundedCornerShape(12.dp),
        color = colors.card,
        contentColor = colors.ink,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(LarisIcons.Scan, contentDescription = null, modifier = Modifier.size(17.dp))
            Text("Scan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
        }
    }
}
