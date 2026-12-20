package com.example.toko_kelontong

import com.example.toko_kelontong.data.api.CashierApi
import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.api.TransactionApi
import com.example.toko_kelontong.data.local.Session
import com.example.toko_kelontong.data.model.AddToCartRequest
import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.Cart
import com.example.toko_kelontong.data.model.CartItem
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.model.HistoryPage
import com.example.toko_kelontong.data.model.PaymentMethodInfo
import com.example.toko_kelontong.data.model.PaymentMethods
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ProductPage
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.model.TransactionRequest
import com.example.toko_kelontong.data.model.UpdateCartQtyRequest
import com.example.toko_kelontong.data.repository.CashierRepository
import com.example.toko_kelontong.data.repository.CatalogChanges
import com.example.toko_kelontong.data.repository.CategoryRepository
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.ui.cashier.CashierEvent
import com.example.toko_kelontong.ui.cashier.CashierViewModel
import com.example.toko_kelontong.ui.cashier.PaymentMethod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.lang.reflect.Proxy

/**
 * Test alur kasir: pilih produk -> keranjang -> bayar -> sukses.
 * API diganti fake sehingga tidak perlu server; coroutine dijalankan langsung (Unconfined).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CashierViewModelTest {

    private lateinit var cashierApi: FakeCashierApi
    private lateinit var transactionApi: FakeTransactionApi
    private lateinit var session: MutableStateFlow<Session>
    private lateinit var vm: CashierViewModel

    private val gula = Product(id = 2, nama = "Gula Pasir", hargaJual = 15_000.0, stok = 10.0)
    private val itemGula = CartItem(productId = 2, namaProduk = "Gula Pasir", hargaJual = 15_000.0, qty = 2.0, subtotal = 30_000.0)
    private val cartIsi = Cart(items = listOf(itemGula), jumlahProduk = 1, jumlahItem = 2.0, total = 30_000.0)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        cashierApi = FakeCashierApi()
        transactionApi = FakeTransactionApi()
        session = MutableStateFlow(Session(token = "token-kasir", peran = "kasir"))
        vm = CashierViewModel(
            CashierRepository(cashierApi, transactionApi),
            ProductRepository(FakeCatalogApi, CatalogChanges()),
            CategoryRepository(FakeCatalogApi, CatalogChanges()),
            session,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** Ambil semua event yang sudah dikirim tanpa menunggu. */
    private fun drainMessages(): List<String> {
        val out = mutableListOf<String>()
        val channel = vm.javaClass.getDeclaredField("_events").apply { isAccessible = true }
            .get(vm) as kotlinx.coroutines.channels.Channel<*>
        while (true) {
            val e = channel.tryReceive().getOrNull() ?: break
            if (e is CashierEvent.Message) out += e.text
        }
        return out
    }

    private fun isiKeranjang() {
        cashierApi.cartResponse = ok(cartIsi)
        vm.onPickScreenShown()
        assertEquals(cartIsi, vm.state.value.cart)
    }

    // ---------- Layar pilih produk ----------

    @Test
    fun `TC01 membuka layar kasir memuat status toko, kategori, dan keranjang`() {
        cashierApi.storeStatus = StatusToko(buka = true, keterangan = "Buka")
        isiKeranjang()
        assertTrue(vm.state.value.storeOpen)
        assertEquals(CategoryList(), vm.state.value.categories)
    }

    @Test
    fun `TC02 tambah produk yang tersedia mengirim id produk qty 1`() {
        cashierApi.cartResponse = ok(cartIsi)
        vm.addProduct(gula)
        assertEquals(2, cashierApi.lastAdd?.productId)
        assertEquals(1L, cashierApi.lastAdd?.qty)
        assertEquals(30_000.0, vm.state.value.total, 0.0)
        assertFalse(vm.state.value.cartBusy)
    }

    @Test
    fun `TC03 produk stok habis tidak dikirim ke server`() {
        vm.addProduct(gula.copy(stok = 0.0, stokHabis = true))
        assertNull(cashierApi.lastAdd)
        assertEquals(listOf("Gula Pasir sedang habis."), drainMessages())
    }

    @Test
    fun `TC04 semua stok sudah di keranjang tidak bisa ditambah lagi`() {
        isiKeranjang()
        vm.addProduct(gula.copy(stok = 2.0))
        assertNull(cashierApi.lastAdd)
        assertEquals(listOf("Semua stok Gula Pasir sudah di keranjang."), drainMessages())
    }

    @Test
    fun `TC05 toko tutup mengunci penambahan produk dan scan`() {
        cashierApi.storeStatus = StatusToko(buka = false, pesanTutup = "Toko tutup pukul 21.00")
        vm.onPickScreenShown()
        vm.addProduct(gula)
        assertFalse(vm.canScan())
        assertNull(cashierApi.lastAdd)
        assertEquals(listOf("Toko tutup pukul 21.00", "Toko tutup pukul 21.00"), drainMessages())
    }

    // ---------- Barcode ----------

    @Test
    fun `TC06 scan barcode valid menambah produk dan menampilkan pesan server`() {
        cashierApi.cartResponse = ok(cartIsi, message = "Gula Pasir ditambahkan ke keranjang.")
        vm.onBarcodeScanned(" 8992761100036 ")
        assertEquals("8992761100036", cashierApi.lastAdd?.barcode)
        assertEquals(listOf("Gula Pasir ditambahkan ke keranjang."), drainMessages())
    }

    @Test
    fun `TC07 scan kode bukan barcode ditolak`() {
        vm.onBarcodeScanned("https://contoh.id")
        assertNull(cashierApi.lastAdd)
        assertEquals(1, drainMessages().size)
    }

    @Test
    fun `TC08 ketik barcode di pencarian lalu cari menambah produk dan mengosongkan pencarian`() {
        cashierApi.cartResponse = ok(cartIsi)
        vm.onSearchChange("8992761100036")
        vm.onSearchSubmit()
        assertEquals("8992761100036", cashierApi.lastAdd?.barcode)
        assertEquals("", vm.state.value.search)
    }

    @Test
    fun `TC09 ketik nama produk lalu cari tidak menambah ke keranjang`() {
        vm.onSearchChange("gula")
        vm.onSearchSubmit()
        assertNull(cashierApi.lastAdd)
        assertEquals("gula", vm.state.value.search)
    }

    @Test
    fun `TC10 barcode tidak dikenal menampilkan pesan error server`() {
        cashierApi.cartResponse = error(404, """{"message":"Produk dengan barcode itu tidak ditemukan."}""")
        vm.onBarcodeScanned("12345678")
        assertEquals(listOf("Produk dengan barcode itu tidak ditemukan."), drainMessages())
    }

    // ---------- Keranjang ----------

    @Test
    fun `TC11 tombol plus mengirim qty akhir bukan selisih`() {
        vm.increment(itemGula)
        assertEquals(2 to 3L, cashierApi.lastPatch)
    }

    @Test
    fun `TC12 tombol plus diblokir saat batas stok tercapai`() {
        vm.increment(itemGula.copy(batasStok = true))
        assertNull(cashierApi.lastPatch)
        assertEquals(listOf("Batas stok Gula Pasir tercapai."), drainMessages())
    }

    @Test
    fun `TC13 tombol minus mengurangi qty`() {
        vm.decrement(itemGula)
        assertEquals(2 to 1L, cashierApi.lastPatch)
    }

    @Test
    fun `TC14 tombol minus pada qty 1 menghapus produk`() {
        vm.decrement(itemGula.copy(qty = 1.0))
        assertNull(cashierApi.lastPatch)
        assertEquals(2, cashierApi.lastRemoved)
    }

    @Test
    fun `TC15 produk desimal (kg) dikurangi tetap desimal`() {
        vm.decrement(itemGula.copy(qty = 1.5))
        assertEquals(2 to 0.5, cashierApi.lastPatch)
    }

    @Test
    fun `TC16 batal penjualan mengosongkan keranjang`() {
        isiKeranjang()
        cashierApi.cartResponse = ok(Cart())
        vm.clearCart()
        assertTrue(cashierApi.cleared)
        assertTrue(vm.state.value.cart.items.isEmpty())
    }

    @Test
    fun `TC17 error 423 saat ubah keranjang memuat ulang status toko`() {
        cashierApi.cartResponse = error(423, """{"message":"Toko sedang tutup."}""")
        cashierApi.storeStatus = StatusToko(buka = false)
        vm.addProduct(gula)
        assertFalse(vm.state.value.storeOpen)
        assertEquals(listOf("Toko sedang tutup."), drainMessages())
    }

    // ---------- Pembayaran ----------

    @Test
    fun `TC18 input uang hanya menyimpan digit tanpa nol di depan`() {
        vm.onCashReceivedChange("Rp 0080.000")
        assertEquals("80000", vm.state.value.cashReceived)
        vm.onCashReceivedChange("1234567890123456")
        assertEquals(12, vm.state.value.cashReceived.length)
    }

    @Test
    fun `TC19 tunai tanpa nominal ditolak`() {
        isiKeranjang()
        vm.submit()
        assertEquals("Masukkan jumlah uang dari pembeli.", vm.state.value.saveError)
        assertNull(transactionApi.lastRequest)
    }

    @Test
    fun `TC20 tunai kurang dari total ditolak`() {
        isiKeranjang()
        vm.setCashReceived(20_000)
        vm.submit()
        assertEquals("Uang diterima kurang dari total tagihan.", vm.state.value.saveError)
        assertNull(transactionApi.lastRequest)
    }

    @Test
    fun `TC21 tunai cukup tersimpan, kembalian benar, keranjang kosong`() {
        isiKeranjang()
        vm.setCashReceived(50_000)
        assertEquals(20_000.0, vm.state.value.change, 0.0)
        transactionApi.response = okTrx(Transaction(nomor = "TRX-001", total = 30_000.0, kembalian = 20_000.0))
        vm.submit()

        val req = transactionApi.lastRequest!!
        assertEquals("tunai", req.metodeBayar)
        assertEquals(50_000.0, req.uangDiterima!!, 0.0)
        assertNull(req.danaDikonfirmasi)

        val s = vm.state.value
        assertEquals("TRX-001", s.receipt?.nomor)
        assertTrue(s.cart.items.isEmpty())
        assertEquals("", s.cashReceived)
        assertEquals(1, s.productsVersion)
        assertFalse(s.isSaving)
    }

    @Test
    fun `TC22 keranjang kosong tidak bisa dibayar`() {
        vm.setCashReceived(50_000)
        vm.submit()
        assertNull(transactionApi.lastRequest)
    }

    @Test
    fun `TC23 QRIS wajib centang dana sudah masuk`() {
        isiKeranjang()
        vm.onPaymentMethodChange(PaymentMethod.Qris)
        vm.submit()
        assertEquals("Centang setelah dana QRIS benar-benar masuk.", vm.state.value.saveError)

        transactionApi.response = okTrx(Transaction(nomor = "TRX-002"))
        vm.onQrisConfirmedChange(true)
        vm.submit()
        val req = transactionApi.lastRequest!!
        assertEquals("qris", req.metodeBayar)
        assertEquals(true, req.danaDikonfirmasi)
        assertNull(req.uangDiterima)
    }

    @Test
    fun `TC24 transfer langsung bisa disimpan tanpa uang diterima`() {
        isiKeranjang()
        vm.onPaymentMethodChange(PaymentMethod.Transfer)
        transactionApi.response = okTrx(Transaction(nomor = "TRX-003"))
        vm.submit()
        assertEquals("transfer", transactionApi.lastRequest?.metodeBayar)
        assertNull(transactionApi.lastRequest?.uangDiterima)
    }

    @Test
    fun `TC24b setelah tersimpan metode bayar kembali ke Tunai`() {
        isiKeranjang()
        vm.onPaymentMethodChange(PaymentMethod.Transfer)
        transactionApi.response = okTrx(Transaction(nomor = "TRX-004"))
        vm.submit()
        assertEquals(PaymentMethod.Tunai, vm.state.value.paymentMethod)
    }

    @Test
    fun `TC25 metode bayar nonaktif tidak bisa dipilih`() {
        cashierApi.paymentMethods = PaymentMethods(
            tunai = PaymentMethodInfo("Tunai", aktif = true),
            qris = PaymentMethodInfo("QRIS", aktif = false, pesan = "QRIS belum diatur pemilik."),
        )
        vm.onPayScreenShown()
        vm.onPaymentMethodChange(PaymentMethod.Qris)
        assertEquals(PaymentMethod.Tunai, vm.state.value.paymentMethod)
        assertEquals(listOf("QRIS belum diatur pemilik."), drainMessages())
    }

    @Test
    fun `TC26 metode terpilih yang dinonaktifkan pindah ke metode aktif pertama`() {
        cashierApi.paymentMethods = PaymentMethods(
            tunai = PaymentMethodInfo("Tunai", aktif = false),
            transfer = PaymentMethodInfo("Transfer", aktif = true),
        )
        vm.onPayScreenShown()
        assertEquals(PaymentMethod.Transfer, vm.state.value.paymentMethod)
        assertFalse(vm.state.value.isMethodActive(PaymentMethod.Tunai))
    }

    @Test
    fun `TC27 gagal simpan memakai ulang id_permintaan agar tidak tersimpan dua kali`() {
        isiKeranjang()
        vm.setCashReceived(50_000)
        transactionApi.response = error(500, "")
        vm.submit()
        val idPertama = transactionApi.lastRequest!!.idPermintaan
        assertEquals("Server sedang bermasalah. Coba lagi nanti.", vm.state.value.saveError)

        transactionApi.response = okTrx(Transaction(nomor = "TRX-004"))
        vm.submit()
        assertEquals(idPertama, transactionApi.lastRequest!!.idPermintaan)
    }

    @Test
    fun `TC28 transaksi berikutnya memakai id_permintaan baru`() {
        isiKeranjang()
        vm.setCashReceived(50_000)
        transactionApi.response = okTrx(Transaction(nomor = "TRX-005"))
        vm.submit()
        val idPertama = transactionApi.lastRequest!!.idPermintaan
        vm.startNewTransaction()
        assertNull(vm.state.value.receipt)

        isiKeranjang()
        vm.setCashReceived(50_000)
        vm.submit()
        assertNotEquals(idPertama, transactionApi.lastRequest!!.idPermintaan)
    }

    @Test
    fun `TC29 error 422 menampilkan pesan per kolom dan memuat ulang keranjang`() {
        isiKeranjang()
        vm.setCashReceived(50_000)
        transactionApi.response = error(
            422,
            """{"message":"Data tidak valid","errors":{"keranjang":["Stok Gula Pasir tidak cukup."]}}""",
        )
        val getCartSebelum = cashierApi.getCartCount
        vm.submit()
        assertEquals("Stok Gula Pasir tidak cukup.", vm.state.value.saveError)
        assertTrue(cashierApi.getCartCount > getCartSebelum)
        assertFalse(vm.state.value.isSaving)
    }

    // ---------- Sesi ----------

    @Test
    fun `TC30 logout membersihkan keranjang dan data kasir`() {
        isiKeranjang()
        vm.setCashReceived(50_000)
        session.value = Session()
        assertTrue(vm.state.value.cart.items.isEmpty())
        assertEquals("", vm.state.value.cashReceived)
    }

    // ---------- Fake API ----------

    private fun <T> ok(data: T, message: String? = null): Response<ApiResponse<T>> =
        Response.success(ApiResponse(message = message, data = data))

    private fun okTrx(trx: Transaction) = ok(trx)

    private fun <T> error(code: Int, body: String): Response<ApiResponse<T>> =
        Response.error(code, body.toResponseBody("application/json".toMediaType()))

    private class FakeCashierApi : CashierApi {
        var storeStatus = StatusToko(buka = true)
        var paymentMethods = PaymentMethods()
        var cartResponse: Response<ApiResponse<Cart>> = Response.success(ApiResponse(data = Cart()))
        var lastAdd: AddToCartRequest? = null
        var lastPatch: Pair<Int, Number>? = null
        var lastRemoved: Int? = null
        var cleared = false
        var getCartCount = 0

        override suspend fun getStoreStatus() = Response.success(ApiResponse(data = storeStatus))
        override suspend fun getPaymentMethods() = Response.success(ApiResponse(data = paymentMethods))
        override suspend fun getCart(): Response<ApiResponse<Cart>> {
            getCartCount++
            return cartResponse
        }
        override suspend fun addToCart(body: AddToCartRequest): Response<ApiResponse<Cart>> {
            lastAdd = body
            return cartResponse
        }
        override suspend fun updateCartQty(productId: Int, body: UpdateCartQtyRequest): Response<ApiResponse<Cart>> {
            lastPatch = productId to body.qty
            return cartResponse
        }
        override suspend fun removeFromCart(productId: Int): Response<ApiResponse<Cart>> {
            lastRemoved = productId
            return cartResponse
        }
        override suspend fun clearCart(): Response<ApiResponse<Cart>> {
            cleared = true
            return cartResponse
        }
    }

    private class FakeTransactionApi : TransactionApi {
        var response: Response<ApiResponse<Transaction>> = Response.success(ApiResponse(data = Transaction()))
        var lastRequest: TransactionRequest? = null

        override suspend fun getHistory(rentang: String, query: String?, page: Int, perPage: Int): Response<HistoryPage> =
            Response.success(HistoryPage())
        override suspend fun createTransaction(body: TransactionRequest): Response<ApiResponse<Transaction>> {
            lastRequest = body
            return response
        }
        override suspend fun getTransaction(id: Int): Response<ApiResponse<Transaction>> = response
    }

    /** API katalog yang hanya mendukung kategori dan produk kosong; fungsi lain dianggap tidak dipakai. */
    private object FakeCatalogApi : CatalogApi by unsupportedCatalogApi() {
        override suspend fun getCategories(): Response<CategoryList> = Response.success(CategoryList())
        override suspend fun getProducts(
            search: String?, categoryId: Int?, page: Int, perPage: Int, sort: String?,
            status: String?, ketersediaan: String?,
        ): Response<ProductPage> = Response.success(ProductPage())
    }
}

private fun unsupportedCatalogApi(): CatalogApi = Proxy.newProxyInstance(
    CatalogApi::class.java.classLoader,
    arrayOf(CatalogApi::class.java),
) { _, method, _ -> throw UnsupportedOperationException(method.name) } as CatalogApi
