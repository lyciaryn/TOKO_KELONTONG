package com.example.toko_kelontong.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.model.Cart
import com.example.toko_kelontong.data.model.CartItem
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.TransactionRequest
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.CashierRepository
import com.example.toko_kelontong.data.repository.CategoryRepository
import com.example.toko_kelontong.data.repository.ProductFilter
import com.example.toko_kelontong.data.repository.Ketersediaan
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.data.repository.ProductSort
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * ViewModel seluruh alur kasir (pilih produk -> keranjang -> bayar -> sukses), mengikuti
 * docs/API.md backend. Keranjang disimpan di server; aplikasi hanya menampilkan isi keranjang
 * terakhir yang dikembalikan server.
 *
 * Di-scope ke Activity (lihat CashierNavigation) karena dipakai bersama oleh keempat layar kasir.
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class CashierViewModel(
    private val cashierRepository: CashierRepository,
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    session: Flow<Session>,
) : ViewModel() {

    private val _state = MutableStateFlow(CashierUiState())
    val state: StateFlow<CashierUiState> = _state.asStateFlow()

    private val _events = Channel<CashierEvent>(Channel.BUFFERED)
    val events: Flow<CashierEvent> = _events.receiveAsFlow()

    /**
     * Grid produk memakai Paging yang sama dengan tab Produk, ditambah filter "Atur layar kasir":
     * ketersediaan dan urutan (bawaan Terlaris 30 hari). Filter ketersediaan bergantung pada isi
     * keranjang, jadi grid dimuat ulang saat keranjang berubah selama filter itu aktif.
     */
    val products: Flow<PagingData<Product>> = combine(
        _state.map { it.search.trim() }
            .distinctUntilChanged()
            .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MS },
        _state.map { Triple(it.categoryId, it.ketersediaan, it.urut) }.distinctUntilChanged(),
        _state.map { s -> if (s.ketersediaan == Ketersediaan.Semua) null else s.cart.items.map { it.productId to it.qty } }
            .distinctUntilChanged(),
    ) { search, (category, ketersediaan, urut), _ ->
        ProductFilter(search, category, ketersediaan = ketersediaan) to urut
    }
        .distinctUntilChanged()
        .flatMapLatest { (filter, urut) ->
            productRepository.products(filter, urut) { meta -> _state.update { it.copy(jumlahProduk = meta.total) } }
        }
        .cachedIn(viewModelScope)

    // ---------- Sheet "Atur layar kasir" ----------

    fun bukaAturLayar() {
        val s = _state.value
        ubahDraft(DraftKasir(s.categoryId, s.ketersediaan, s.urut, s.ringkas))
    }

    fun ubahDraft(baru: DraftKasir) {
        val lama = _state.value.draft
        _state.update { it.copy(draft = baru.copy(jumlah = null)) }
        hitungDraft?.cancel()
        hitungDraft = viewModelScope.launch {
            if (lama != null) delay(150)
            val hasil = productRepository.count(
                ProductFilter(_state.value.search, baru.categoryId, ketersediaan = baru.ketersediaan),
            )
            if (hasil is ApiResult.Success) {
                _state.update { s -> s.copy(draft = s.draft?.copy(jumlah = hasil.data?.total ?: 0)) }
            }
        }
    }

    fun aturUlangDraft() = ubahDraft(DraftKasir())

    fun terapkanDraft() {
        val d = _state.value.draft ?: return
        _state.update { it.copy(categoryId = d.categoryId, ketersediaan = d.ketersediaan, urut = d.urut, ringkas = d.ringkas, draft = null) }
    }

    fun tutupAturLayar() {
        hitungDraft?.cancel()
        _state.update { it.copy(draft = null) }
    }

    /** Lencana filter di baris ringkasan ditekan: kembalikan filter itu ke bawaan. */
    fun hapusKetersediaan() = _state.update { it.copy(ketersediaan = Ketersediaan.Semua) }
    fun hapusUrutan() = _state.update { it.copy(urut = ProductSort.Terlaris) }

    private var hitungDraft: Job? = null

    /** Panggilan keranjang dijalankan berurutan agar hasilnya tidak saling menimpa. */
    private val cartMutex = Mutex()

    private var scanFeedbackSeq = 0L

    /** UUID id_permintaan transaksi yang sedang dibayar; dipakai ulang saat kirim ulang. */
    private var pendingRequestId: String? = null

    init {
        // Masuk akun -> muat keranjang supaya lencana di tab Kasir langsung benar.
        viewModelScope.launch {
            session.map { it.isLoggedIn }
                .distinctUntilChanged()
                .collect { loggedIn -> if (loggedIn) loadCart() }
        }
        // Keluar akun -> bersihkan keranjang dan data kasir lama dari layar.
        viewModelScope.launch {
            session.map { it.isLoggedIn }
                .distinctUntilChanged()
                .drop(1)
                .collect { loggedIn -> if (!loggedIn) reset() }
        }
    }

    // ---------- Saat layar tampil ----------

    /** Layar pilih produk: segarkan status toko, kategori, dan keranjang. */
    fun onPickScreenShown() {
        refreshStoreStatus()
        loadCategories()
        loadCart()
    }

    /** Layar bayar: pastikan status toko dan metode bayar terbaru (docs bagian 6 poin 4). */
    fun onPayScreenShown() {
        refreshStoreStatus()
        loadPaymentMethods()
    }

    private fun refreshStoreStatus() {
        viewModelScope.launch {
            val result = cashierRepository.getStoreStatus()
            if (result is ApiResult.Success) _state.update { it.copy(storeStatus = result.data) }
        }
    }

    private fun loadPaymentMethods() {
        viewModelScope.launch {
            val result = cashierRepository.getPaymentMethods()
            val methods = (result as? ApiResult.Success)?.data ?: return@launch
            _state.update { s ->
                // Bila metode terpilih nonaktif, pindah ke metode aktif pertama.
                val selected = s.paymentMethod.takeIf { methods.infoOf(it)?.aktif != false }
                    ?: PaymentMethod.entries.firstOrNull { methods.infoOf(it)?.aktif != false }
                    ?: s.paymentMethod
                s.copy(paymentMethods = methods, paymentMethod = selected)
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val result = categoryRepository.getAll()
            // Gagal memuat kategori tidak memblokir kasir: chip "Semua" tetap bisa dipakai.
            if (result is ApiResult.Success) _state.update { it.copy(categories = result.data) }
        }
    }

    private fun loadCart() {
        viewModelScope.launch {
            cartMutex.withLock {
                val result = cashierRepository.getCart()
                if (result is ApiResult.Success) _state.update { it.copy(cart = result.data ?: Cart()) }
            }
        }
    }

    // ---------- Pencarian, filter, barcode ----------

    fun onSearchChange(value: String) {
        _state.update { it.copy(search = value) }
    }

    fun onCategoryChange(categoryId: Int?) {
        _state.update { it.copy(categoryId = categoryId) }
    }

    /**
     * Tombol "cari" di keyboard. Bila isinya barcode (>= 8 digit angka),
     * produk langsung masuk keranjang lewat POST /keranjang {barcode}.
     */
    fun onSearchSubmit() {
        val text = _state.value.search.trim()
        if (!CashierMath.looksLikeBarcode(text)) return
        addByBarcode(text, clearSearch = true)
    }

    /** Dipanggil sebelum kamera dibuka: toko tutup -> tidak ada gunanya memindai. */
    fun canScan(): Boolean = guardStoreOpen()

    /** Hasil pemindai kamera. Hanya barcode produk (angka, minimal 8 digit) yang diterima. */
    fun onBarcodeScanned(raw: String) {
        val code = raw.trim()
        if (!CashierMath.looksLikeBarcode(code)) {
            message("Kode “$code” bukan barcode produk.")
            return
        }
        addByBarcode(code)
    }

    fun onScanFailed(reason: String) {
        message(reason)
    }

    // ---------- Pemindai terus-menerus (kamera tetap terbuka) ----------

    fun onScannerOpened() {
        _state.update { it.copy(scanFeedback = null) }
    }

    /**
     * Kasir menekan tombol scan setelah barcode terbaca di kamera: tepat satu kali masuk keranjang
     * per tekanan. Hasilnya ditampilkan sebagai [ScanFeedback], bukan toast, karena layar pemindai
     * tetap terbuka.
     */
    fun onScanConfirmed(raw: String) {
        val code = raw.trim()
        val s = _state.value
        if (s.cartBusy) return // tekanan beruntun saat permintaan sebelumnya belum selesai
        when {
            !CashierMath.looksLikeBarcode(code) -> showScanFeedback("Kode ini bukan barcode produk.", isError = true)
            !s.storeOpen -> showScanFeedback(s.closedMessage, isError = true)
            else -> cartCall(
                onSuccess = { showScanFeedback(it ?: "Produk ditambahkan ke keranjang.", isError = false) },
                onError = { showScanFeedback(it, isError = true) },
            ) { cashierRepository.addBarcode(code) }
        }
    }

    fun clearScanFeedback(id: Long) {
        _state.update { if (it.scanFeedback?.id == id) it.copy(scanFeedback = null) else it }
    }

    private fun showScanFeedback(text: String, isError: Boolean) {
        _state.update { it.copy(scanFeedback = ScanFeedback(++scanFeedbackSeq, text, isError)) }
    }

    fun addByBarcode(barcode: String, clearSearch: Boolean = false) {
        if (!guardStoreOpen()) return
        cartCall(onSuccess = { serverMessage ->
            if (clearSearch) onSearchChange("")
            // Server membalas mis. "Gula Pasir ditambahkan ke keranjang." -> beri umpan balik ke kasir.
            serverMessage?.let { message(it, isError = false) }
        }) { cashierRepository.addBarcode(barcode) }
    }

    // ---------- Keranjang ----------

    /** [onAdded] dipanggil setelah server menerima, mis. untuk menutup lembar detail produk. */
    fun addProduct(product: Product, onAdded: () -> Unit = {}) {
        if (!guardStoreOpen()) return
        when {
            product.stokHabis || product.stok <= 0 ->
                message("${product.nama} sedang habis.")
            product.stok - _state.value.qtyInCart(product.id) <= 0 ->
                message("Semua stok ${product.nama} sudah di keranjang.")
            else -> cartCall(onSuccess = { onAdded() }) { cashierRepository.addProduct(product.id) }
        }
    }

    fun increment(item: CartItem) {
        if (item.batasStok) {
            message("Batas stok ${item.namaProduk} tercapai.")
            return
        }
        cartCall { cashierRepository.updateQty(item.productId, item.qty + 1) }
    }

    /** Kurangi 1; bila hasilnya 0 atau kurang, produk dihapus dari keranjang. */
    fun decrement(item: CartItem) {
        val next = item.qty - 1
        if (next <= 0) remove(item) else cartCall { cashierRepository.updateQty(item.productId, next) }
    }

    fun remove(item: CartItem) {
        cartCall(onSuccess = { _events.trySend(CashierEvent.Removed(item)) }) { cashierRepository.remove(item.productId) }
    }

    /** "Urungkan": kembalikan produk yang baru dihapus dengan jumlah semula. */
    fun undoRemove(item: CartItem) {
        cartCall { cashierRepository.addProduct(item.productId, item.qty) }
    }

    /** Juga dipakai saat kasir membatalkan penjualan; stok tidak berubah. */
    fun clearCart() {
        cartCall(onSuccess = { pendingRequestId = null }) { cashierRepository.clear() }
    }

    private fun cartCall(
        onSuccess: (serverMessage: String?) -> Unit = {},
        onError: (String) -> Unit = { message(it) },
        call: suspend () -> ApiResult<Cart>,
    ) {
        viewModelScope.launch {
            cartMutex.withLock {
                _state.update { it.copy(cartBusy = true) }
                when (val result = call()) {
                    is ApiResult.Success -> {
                        _state.update { it.copy(cartBusy = false, cart = result.data ?: Cart(), saveError = null) }
                        onSuccess(result.message)
                    }
                    is ApiResult.Error -> {
                        _state.update { it.copy(cartBusy = false) }
                        onError(result.message)
                        if (result.code == HTTP_LOCKED) refreshStoreStatus()
                    }
                }
            }
        }
    }

    private fun guardStoreOpen(): Boolean {
        val s = _state.value
        if (!s.storeOpen) message(s.closedMessage)
        return s.storeOpen
    }

    // ---------- Pembayaran ----------

    fun onPaymentMethodChange(method: PaymentMethod) {
        val info = _state.value.paymentMethods?.infoOf(method)
        if (info != null && !info.aktif) {
            message(info.pesan ?: "Metode ${method.label} sedang tidak aktif.")
            return
        }
        _state.update { it.copy(paymentMethod = method, saveError = null, qrisConfirmed = false) }
    }

    fun onCashReceivedChange(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(MAX_CASH_DIGITS).trimStart('0')
        _state.update { it.copy(cashReceived = digits, saveError = null) }
    }

    fun setCashReceived(amount: Long) = onCashReceivedChange(amount.toString())

    fun onNoteChange(note: String) {
        _state.update { it.copy(note = note.take(CashierMath.MAKS_CATATAN)) }
    }

    fun onQrisConfirmedChange(confirmed: Boolean) {
        _state.update { it.copy(qrisConfirmed = confirmed, saveError = null) }
    }

    fun submit() {
        val s = _state.value
        if (s.isSaving || s.cart.items.isEmpty()) return
        val localError = when {
            !s.storeOpen -> s.closedMessage
            s.paymentMethod == PaymentMethod.Tunai && s.cashReceived.isEmpty() ->
                "Masukkan jumlah uang dari pembeli."
            s.paymentMethod == PaymentMethod.Tunai && s.cashReceivedAmount < s.total ->
                "Uang diterima kurang dari total tagihan."
            s.paymentMethod == PaymentMethod.Qris && !s.qrisConfirmed ->
                "Centang setelah dana QRIS benar-benar masuk."
            else -> null
        }
        if (localError != null) {
            _state.update { it.copy(saveError = localError) }
            return
        }

        // UUID yang sama dipakai ulang bila percobaan sebelumnya gagal, agar tidak tersimpan dua kali.
        val requestId = pendingRequestId ?: UUID.randomUUID().toString().also { pendingRequestId = it }
        val body = TransactionRequest(
            idPermintaan = requestId,
            metodeBayar = s.paymentMethod.apiValue,
            uangDiterima = if (s.paymentMethod == PaymentMethod.Tunai) s.cashReceivedAmount else null,
            danaDikonfirmasi = if (s.paymentMethod == PaymentMethod.Qris) true else null,
            catatan = CashierMath.catatanUntukApi(s.note),
        )

        _state.update { it.copy(isSaving = true, saveError = null) }
        viewModelScope.launch {
            when (val result = cashierRepository.checkout(body)) {
                is ApiResult.Success -> {
                    pendingRequestId = null
                    _state.update {
                        it.copy(
                            isSaving = false,
                            cart = Cart(), // server sudah mengosongkan keranjang
                            cashReceived = "",
                            qrisConfirmed = false,
                            note = "",
                            // Transaksi berikutnya mulai lagi dari metode bawaan, bukan metode terakhir.
                            paymentMethod = PaymentMethod.entries
                                .firstOrNull { m -> it.paymentMethods?.infoOf(m)?.aktif != false }
                                ?: PaymentMethod.Tunai,
                            receipt = result.data,
                            productsVersion = it.productsVersion + 1, // stok sudah berubah
                        )
                    }
                    _events.send(CashierEvent.Saved)
                }
                is ApiResult.Error -> {
                    val fieldMessage = listOf("uang_diterima", "dana_dikonfirmasi", "metode_bayar", "keranjang")
                        .firstNotNullOfOrNull { result.fieldErrors[it] }
                    _state.update { it.copy(isSaving = false, saveError = fieldMessage ?: result.message) }
                    when (result.code) {
                        HTTP_LOCKED -> refreshStoreStatus()
                        HTTP_UNPROCESSABLE -> {
                            // Stok/produk/metode bisa berubah sejak masuk keranjang.
                            loadCart()
                            loadPaymentMethods()
                        }
                    }
                }
            }
        }
    }

    fun startNewTransaction() {
        pendingRequestId = null
        _state.update {
            it.copy(receipt = null, cashReceived = "", qrisConfirmed = false, note = "", saveError = null)
        }
    }

    private fun reset() {
        pendingRequestId = null
        _state.value = CashierUiState()
    }

    private fun message(text: String, isError: Boolean = true) {
        _events.trySend(CashierEvent.Message(text, isError))
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
        const val MAX_CASH_DIGITS = 12
        const val HTTP_UNPROCESSABLE = 422
        const val HTTP_LOCKED = 423
    }
}
