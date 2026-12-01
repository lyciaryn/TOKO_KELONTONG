package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.AddToCartRequest
import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.Cart
import com.example.toko_kelontong.data.model.PaymentMethods
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.UpdateCartQtyRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/** Endpoint alur kasir (docs/API.md: Toko dan Keranjang). Simpan transaksi ada di [TransactionApi]. */
interface CashierApi {

    @GET("toko/status")
    suspend fun getStoreStatus(): Response<ApiResponse<StatusToko>>

    @GET("pembayaran/metode")
    suspend fun getPaymentMethods(): Response<ApiResponse<PaymentMethods>>

    @GET("keranjang")
    suspend fun getCart(): Response<ApiResponse<Cart>>

    @POST("keranjang")
    suspend fun addToCart(@Body body: AddToCartRequest): Response<ApiResponse<Cart>>

    @PATCH("keranjang/{id_produk}")
    suspend fun updateCartQty(
        @Path("id_produk") productId: Int,
        @Body body: UpdateCartQtyRequest,
    ): Response<ApiResponse<Cart>>

    @DELETE("keranjang/{id_produk}")
    suspend fun removeFromCart(@Path("id_produk") productId: Int): Response<ApiResponse<Cart>>

    @DELETE("keranjang")
    suspend fun clearCart(): Response<ApiResponse<Cart>>
}
