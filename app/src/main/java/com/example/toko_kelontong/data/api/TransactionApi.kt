package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.HistoryPage
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.model.TransactionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApi {

    /** Layar Riwayat. Kasir otomatis hanya mendapat transaksinya sendiri. */
    @GET("transaksi")
    suspend fun getHistory(
        @Query("rentang") rentang: String,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
    ): Response<HistoryPage>

    @POST("transaksi")
    suspend fun createTransaction(
        @Body body: TransactionRequest,
    ): Response<ApiResponse<Transaction>>

    @GET("transaksi/{id}")
    suspend fun getTransaction(@Path("id") id: Int): Response<ApiResponse<Transaction>>
}
