package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.CashierApi
import com.example.toko_kelontong.data.api.TransactionApi
import com.example.toko_kelontong.data.model.AddToCartRequest
import com.example.toko_kelontong.data.model.Cart
import com.example.toko_kelontong.data.model.PaymentMethods
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.model.TransactionRequest
import com.example.toko_kelontong.data.model.UpdateCartQtyRequest

/** Semua data untuk alur kasir: status toko, metode bayar, keranjang server, dan simpan transaksi. */
class CashierRepository(
    private val api: CashierApi,
    private val transactionApi: TransactionApi,
) {
    suspend fun getStoreStatus(): ApiResult<StatusToko> = safeApiCall { api.getStoreStatus() }
    suspend fun getPaymentMethods(): ApiResult<PaymentMethods> = safeApiCall { api.getPaymentMethods() }

    suspend fun getCart(): ApiResult<Cart> = safeApiCall { api.getCart() }

    suspend fun addProduct(productId: Int, qty: Double = 1.0): ApiResult<Cart> =
        safeApiCall { api.addToCart(AddToCartRequest(productId = productId, qty = qty.asJsonNumber())) }

    suspend fun addBarcode(barcode: String, qty: Double = 1.0): ApiResult<Cart> =
        safeApiCall { api.addToCart(AddToCartRequest(barcode = barcode, qty = qty.asJsonNumber())) }

    suspend fun updateQty(productId: Int, qty: Double): ApiResult<Cart> =
        safeApiCall { api.updateCartQty(productId, UpdateCartQtyRequest(qty.asJsonNumber())) }

    suspend fun remove(productId: Int): ApiResult<Cart> = safeApiCall { api.removeFromCart(productId) }

    /** Juga dipakai saat kasir membatalkan penjualan; stok tidak berubah. */
    suspend fun clear(): ApiResult<Cart> = safeApiCall { api.clearCart() }

    suspend fun checkout(body: TransactionRequest): ApiResult<Transaction> =
        safeApiCall { transactionApi.createTransaction(body) }
}

/** Angka bulat dikirim sebagai 4 (bukan 4.0) agar lolos validasi satuan non-desimal. */
fun Double.asJsonNumber(): Number = if (this % 1.0 == 0.0) toLong() else this
