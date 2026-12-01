package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.AddToCartRequest
import com.example.toko_kelontong.data.model.Cart
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.repository.asJsonNumber
import com.example.toko_kelontong.ui.cashier.CashierMath
import com.example.toko_kelontong.ui.cashier.CashierUiState
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CashierMathTest {

    private val gson = Gson()

    @Test
    fun quickCashOptions_roundsUpToCommonNotes() {
        assertEquals(listOf(75_000L, 80_000L, 100_000L), CashierMath.quickCashOptions(74_000.0))
        assertEquals(listOf(80_000L, 100_000L), CashierMath.quickCashOptions(75_000.0))
        assertEquals(emptyList<Long>(), CashierMath.quickCashOptions(0.0))
    }

    @Test
    fun barcodeDetection_requiresAtLeast8Digits() {
        assertTrue(CashierMath.looksLikeBarcode("8992761100036"))
        assertFalse(CashierMath.looksLikeBarcode("1234567"))
        assertFalse(CashierMath.looksLikeBarcode("gula pasir"))
    }

    @Test
    fun changeAndStoreState() {
        val state = CashierUiState(cart = Cart(total = 73_500.0), cashReceived = "80000")
        assertEquals(6_500.0, state.change, 0.0)
        assertTrue(state.storeOpen) // status belum dimuat dianggap buka
        assertFalse(state.copy(storeStatus = StatusToko(buka = false)).storeOpen)
    }

    @Test
    fun clockOf_readsIsoTime() {
        assertEquals("09.15", CashierMath.clockOf("2026-11-30T09:15:02+07:00"))
        assertEquals("", CashierMath.clockOf(""))
    }

    @Test
    fun cartRequest_sendsWholeNumbersAsIntegers() {
        assertEquals("""{"id_produk":2,"qty":1}""", gson.toJson(AddToCartRequest(productId = 2, qty = 1.0.asJsonNumber())))
        assertEquals("""{"id_produk":2,"qty":1.5}""", gson.toJson(AddToCartRequest(productId = 2, qty = 1.5.asJsonNumber())))
    }

    @Test
    fun checkoutResponse_mapsBackendFields() {
        val json = """
            {"id_transaksi":271,"no_transaksi":"TRX-261130-001","waktu":"2026-11-30T09:15:02+07:00",
             "total":73500,"metode_bayar":"tunai","uang_diterima":80000,"kembalian":6500,
             "jumlah_produk_berkurang":2,
             "peringatan_stok":[{"id_produk":2,"nama_produk":"Gula Pasir","stok":0,"satuan":"kg","habis":true,"pesan":"Gula Pasir: habis"}]}
        """.trimIndent()
        val trx = gson.fromJson(json, Transaction::class.java)
        assertEquals("TRX-261130-001", trx.nomor)
        assertEquals(6_500.0, trx.kembalian, 0.0)
        assertEquals(2, trx.jumlahProdukBerkurang)
        assertEquals("Gula Pasir: habis", trx.peringatanStok.single().pesan)
    }
}
