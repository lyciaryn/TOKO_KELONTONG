package com.example.toko_kelontong.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toko_kelontong.data.model.Category
import com.example.toko_kelontong.data.model.PickedImage
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.StokMasuk
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.CategoryRepository
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.data.repository.StokMasukRepository
import com.example.toko_kelontong.data.repository.TokoRepository
import com.example.toko_kelontong.ui.common.FormEvent
import com.example.toko_kelontong.ui.common.UiState
import com.example.toko_kelontong.ui.common.decimalOnly
import com.example.toko_kelontong.ui.common.digitsOnly
import com.example.toko_kelontong.ui.common.formatHarga
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.toNumberOrNull
import com.example.toko_kelontong.ui.common.todayIso
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormOptions(val categories: List<Category>, val units: List<Satuan>)

data class PhotoState(
    val existingUrl: String? = null,
    val picked: PickedImage? = null,
    val removed: Boolean = false,
) {
    val model: Any? get() = picked?.bytes ?: existingUrl?.takeUnless { removed }
}

data class ProductFormState(
    val options: UiState<FormOptions> = UiState.Loading,
    val form: ProductForm = ProductForm(),
    val photo: PhotoState = PhotoState(),
    val original: Product? = null,
    val errors: Map<ProductField, String> = emptyMap(),
    val saving: Boolean = false,
    /** "Riwayat isi stok" (3 terakhir) di bawah kolom stok, khusus produk yang sudah ada. */
    val riwayatStok: List<StokMasuk> = emptyList(),
    /** Langkah form 6 langkah yang sedang tampil (1..6) dan langkah terjauh yang sudah dibuka. */
    val langkah: Int = 1,
    val maksLangkah: Int = 1,
    /** Terisi setelah tersimpan: layar sukses "sudah di rak!". */
    val selesai: HasilSimpan? = null,
) {
    /** Bagian yang berubah dari data asli (mode ubah). */
    val berubah: Set<Int>
        get() = original?.let { form.bagianBerubah(ProductForm.from(it), photo.picked != null || photo.removed) }.orEmpty()
}

/** Hasil simpan untuk layar sukses. [pesanFoto] terisi bila foto gagal diunggah. */
data class HasilSimpan(val baru: Boolean, val nama: String, val pesanFoto: String? = null)

class ProductFormViewModel(
    private val products: ProductRepository,
    private val categories: CategoryRepository,
    private val toko: TokoRepository,
    private val productId: Int?,
    /** Produk baru dari pencarian kosong: nama langsung terisi kata kuncinya. */
    namaAwal: String = "",
    private val stokMasuk: StokMasukRepository? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(
        // Mode ubah langsung membuka ringkasan (langkah 6), produk baru mulai dari langkah 1.
        ProductFormState(
            form = ProductForm(name = namaAwal.trim()),
            langkah = if (productId != null) JUMLAH_LANGKAH_PRODUK else 1,
            maksLangkah = if (productId != null) JUMLAH_LANGKAH_PRODUK else 1,
        ),
    )
    private var stokMinimumBawaan: Double? = null
    val state: StateFlow<ProductFormState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events: Flow<FormEvent> = _events.receiveAsFlow()

    val isEditing: Boolean = productId != null

    init {
        load()
        muatRiwayatStok()
        viewModelScope.launch {
            products.version.drop(1).collect {
                refreshOptions()
                refreshStock()
                muatRiwayatStok()
            }
        }
    }

    private fun muatRiwayatStok() {
        val id = productId ?: return
        val repo = stokMasuk ?: return
        viewModelScope.launch {
            val hasil = repo.riwayat(id, jumlah = 3)
            if (hasil is ApiResult.Success) _state.update { it.copy(riwayatStok = hasil.data.orEmpty()) }
        }
    }

    /**
     * Setelah Isi stok, stok (dan mungkin harga beli) di server sudah berubah. Kolom itu diganti
     * dengan nilai baru, supaya "Simpan perubahan" tidak menimpa stok kembali ke angka lama.
     */
    private fun refreshStock() {
        val id = productId ?: return
        viewModelScope.launch {
            val fresh = (products.get(id) as? ApiResult.Success)?.data ?: return@launch
            val old = _state.value.original ?: return@launch
            if (fresh.stok == old.stok && fresh.hargaBeli == old.hargaBeli) return@launch
            val loaded = ProductForm.from(fresh)
            _state.update {
                it.copy(original = fresh, form = it.form.copy(stock = loaded.stock, buyPrice = loaded.buyPrice))
            }
        }
    }

    private fun refreshOptions() {
        viewModelScope.launch {
            val categoryResult = async { categories.getAll() }
            val unitResult = async { products.units() }
            val categoryList = (categoryResult.await() as? ApiResult.Success)?.data?.data ?: return@launch
            val units = (unitResult.await() as? ApiResult.Success)?.data ?: return@launch
            _state.update { current ->
                if (current.options !is UiState.Success) return@update current
                current.copy(
                    options = UiState.Success(FormOptions(categoryList, units)),
                    form = current.form.copy(
                        categoryId = current.form.categoryId?.takeIf { id -> categoryList.any { it.id == id } },
                        unitId = current.form.unitId?.takeIf { id -> units.any { it.id == id } },
                    ),
                )
            }
        }
    }

    fun load() {
        _state.update { it.copy(options = UiState.Loading) }
        viewModelScope.launch {
            val categoriesResult = async { categories.getAll() }
            val unitsResult = async { products.units() }
            val productResult = productId?.let { async { products.get(it) } }
            // Produk baru: stok minimum diisi dari "Stok minimum bawaan" di Pengaturan.
            // Kalau gagal dimuat, form tetap terbuka dengan angka bawaan aplikasi.
            val aturanResult = if (productId == null) async { toko.aturan() } else null

            val categoryList = categoriesResult.await()
            val units = unitsResult.await()
            val product = productResult?.await()

            val failure = listOfNotNull(categoryList, units, product).filterIsInstance<ApiResult.Error>().firstOrNull()
            if (failure != null) {
                _state.update { it.copy(options = UiState.Error(failure.message)) }
                return@launch
            }
            val options = FormOptions(
                categories = (categoryList as? ApiResult.Success)?.data?.data.orEmpty(),
                units = (units as? ApiResult.Success)?.data.orEmpty(),
            )
            val loaded = (product as? ApiResult.Success)?.data
            stokMinimumBawaan = (aturanResult?.await() as? ApiResult.Success)?.data?.stokMinimumDefault
            _state.update { current ->
                current.copy(
                    options = UiState.Success(options),
                    original = loaded ?: current.original,
                    form = loaded?.let(ProductForm::from)
                        ?: current.form.withDefaultUnit(options.units).withMinStock(stokMinimumBawaan),
                    photo = loaded?.let { PhotoState(existingUrl = it.photoUrl()) } ?: current.photo,
                )
            }
        }
    }

    fun onNameChange(value: String) = edit(ProductField.Name) { it.copy(name = value) }
    fun onCategoryChange(id: Int) = edit(ProductField.Category) { it.copy(categoryId = id) }
    fun onBuyPriceChange(value: String) = edit(ProductField.BuyPrice) { it.copy(buyPrice = formatHarga(value)) }
    fun onSellPriceChange(value: String) = edit(ProductField.SellPrice) { it.copy(sellPrice = formatHarga(value)) }
    fun onStockChange(value: String) = edit(ProductField.Stock) { it.copy(stock = value.decimalOnly(allowsDecimal(it))) }
    fun onMinStockChange(value: String) = edit(ProductField.MinStock) { it.copy(minStock = value.decimalOnly(allowsDecimal(it))) }
    fun onBarcodeChange(value: String) = edit(ProductField.Barcode) { it.copy(barcode = value.digitsOnly(ProductForm.BARCODE_MAX)) }
    fun onExpiryChange(value: String) = edit(ProductField.Expiry) { it.copy(expiry = value) }

    fun onUnitChange(unit: Satuan) = edit(ProductField.Unit) { form ->
        form.copy(
            unitId = unit.id,
            stock = if (unit.bolehDesimal) form.stock else form.stock.substringBefore(','),
            minStock = if (unit.bolehDesimal) form.minStock else form.minStock.substringBefore(','),
        )
    }

    fun onPhotoPicked(image: PickedImage) = _state.update {
        it.copy(photo = it.photo.copy(picked = image, removed = false), errors = it.errors - ProductField.Photo)
    }

    fun onPhotoRejected(reason: String) = _state.update { it.copy(errors = it.errors + (ProductField.Photo to reason)) }

    fun onPhotoRemoved() = _state.update {
        it.copy(photo = it.photo.copy(picked = null, removed = true), errors = it.errors - ProductField.Photo)
    }

    // ---------- Langkah ----------

    /** Error kolom di langkah [n] saja (langkah lain belum diisi). */
    private fun errorLangkah(n: Int): Map<ProductField, String> {
        val current = _state.value
        val options = (current.options as? UiState.Success)?.data ?: return emptyMap()
        val kolom = KOLOM_PER_LANGKAH[n] ?: return emptyMap()
        return current.form.validate(
            unit = options.units.firstOrNull { it.id == current.form.unitId },
            originalExpiry = current.original?.kedaluwarsa,
            today = todayIso(),
        ).filterKeys { it in kolom }
    }

    /**
     * Pindah ke langkah [n]. Maju (atau pindah di mode ubah) hanya bila langkah sekarang sudah
     * benar; produk baru tidak bisa melompati langkah yang belum pernah dibuka.
     */
    fun keLangkah(n: Int) {
        val s = _state.value
        if (n == s.langkah || n !in 1..JUMLAH_LANGKAH_PRODUK) return
        if (!isEditing && n > s.maksLangkah && n > s.langkah + 1) return
        if (n > s.langkah || isEditing) {
            val e = errorLangkah(s.langkah)
            if (e.isNotEmpty()) {
                _state.update { it.copy(errors = it.errors + e) }
                return
            }
        }
        _state.update { it.copy(langkah = n, maksLangkah = maxOf(it.maksLangkah, n), errors = emptyMap()) }
    }

    /** Tombol Lanjut / Lewati / Kembali ke ringkasan. */
    fun lanjut() = keLangkah(if (isEditing) JUMLAH_LANGKAH_PRODUK else _state.value.langkah + 1)

    /** Tombol kembali di kiri atas. false = tidak ada langkah sebelumnya, layar boleh ditutup. */
    fun mundur(): Boolean {
        val s = _state.value
        return when {
            isEditing && s.langkah < JUMLAH_LANGKAH_PRODUK -> { keLangkah(JUMLAH_LANGKAH_PRODUK); true }
            !isEditing && s.langkah > 1 -> {
                _state.update { it.copy(langkah = it.langkah - 1, errors = emptyMap()) }
                true
            }
            else -> false
        }
    }

    /** Chip "Pasang untung cepat": harga jual = harga beli + persen, dibulatkan. */
    fun pasangUntung(persen: Int) {
        val beli = _state.value.form.buyPrice.toNumberOrNull()
        if (beli == null || beli <= 0) {
            _state.update { it.copy(errors = it.errors + (ProductField.BuyPrice to "Isi harga beli dulu")) }
            return
        }
        onSellPriceChange(hargaDenganUntung(beli, persen).toString())
    }

    /** Tombol - / + di kolom stok dan stok minimum. */
    fun ubahStok(minimum: Boolean, selisih: Int) {
        val form = _state.value.form
        val sekarang = (if (minimum) form.minStock else form.stock).toNumberOrNull() ?: 0.0
        val baru = formatQuantity(maxOf(0.0, sekarang + selisih))
        if (minimum) onMinStockChange(baru) else onStockChange(baru)
    }

    /** "Tambah produk lain" di layar sukses: form kosong lagi dari langkah 1. */
    fun ulang() {
        val units = currentUnits()
        _state.update {
            ProductFormState(
                options = it.options,
                form = ProductForm().withDefaultUnit(units).withMinStock(stokMinimumBawaan),
            )
        }
    }

    fun save() {
        val current = _state.value
        val options = (current.options as? UiState.Success)?.data ?: return
        if (current.saving) return

        val errors = current.form.validate(
            unit = options.units.firstOrNull { it.id == current.form.unitId },
            originalExpiry = current.original?.kedaluwarsa,
            today = todayIso(),
        )
        if (errors.isNotEmpty()) {
            // Bawa ke langkah pertama yang bermasalah.
            _state.update { it.copy(errors = errors, langkah = errors.keys.minOf(::langkahUntuk)) }
            _events.trySend(FormEvent.Failure(INVALID_FORM_MESSAGE))
            return
        }

        _state.update { it.copy(saving = true, errors = emptyMap()) }
        viewModelScope.launch {
            val input = current.form.toInput()
            val result = if (productId == null) products.create(input) else products.update(productId, input)
            when (result) {
                is ApiResult.Error -> reject(result)
                is ApiResult.Success -> finishSave(result.data?.id ?: productId, current)
            }
        }
    }

    fun delete() {
        val id = productId ?: return
        if (_state.value.saving) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = products.delete(id)) {
                is ApiResult.Success -> _events.send(FormEvent.Success("Produk dihapus"))
                is ApiResult.Error -> _events.send(FormEvent.Failure(result.message))
            }
            _state.update { it.copy(saving = false) }
        }
    }

    private suspend fun finishSave(id: Int?, saved: ProductFormState) {
        val photoFailure = id?.let { syncPhoto(it, saved.photo) }
        _state.update {
            it.copy(saving = false, selesai = HasilSimpan(baru = !isEditing, nama = saved.form.name.trim(), pesanFoto = photoFailure))
        }
        if (photoFailure != null) {
            _events.send(FormEvent.Failure("Produk tersimpan, tetapi foto gagal diunggah: $photoFailure"))
        }
    }

    private suspend fun syncPhoto(id: Int, photo: PhotoState): String? {
        val result = when {
            photo.picked != null -> products.uploadPhoto(id, photo.picked)
            photo.removed && photo.existingUrl != null -> products.removePhoto(id)
            else -> return null
        }
        return (result as? ApiResult.Error)?.message
    }

    private suspend fun reject(error: ApiResult.Error) {
        val fieldErrors = error.fieldErrors.mapNotNull { (key, message) ->
            ProductField.fromApiKey(key)?.let { it to message }
        }.toMap()
        _state.update {
            it.copy(
                saving = false,
                errors = fieldErrors,
                langkah = fieldErrors.keys.minOfOrNull(::langkahUntuk) ?: it.langkah,
            )
        }
        _events.send(
            FormEvent.Failure(if (fieldErrors.isEmpty()) error.message else INVALID_FORM_MESSAGE),
        )
    }

    private fun edit(field: ProductField, change: (ProductForm) -> ProductForm) = _state.update {
        it.copy(form = change(it.form), errors = it.errors - field)
    }

    private fun allowsDecimal(form: ProductForm): Boolean = currentUnits().firstOrNull { it.id == form.unitId }?.bolehDesimal == true

    private fun currentUnits(): List<Satuan> = (_state.value.options as? UiState.Success)?.data?.units.orEmpty()

    private fun ProductForm.withDefaultUnit(units: List<Satuan>): ProductForm =
        if (unitId != null) this else copy(unitId = (units.firstOrNull { it.singkatan.equals("pcs", true) } ?: units.firstOrNull())?.id)

    private companion object {
        const val MAX_PRICE_DIGITS = 10
        const val INVALID_FORM_MESSAGE = "Periksa lagi kolom yang ditandai merah."
    }
}
