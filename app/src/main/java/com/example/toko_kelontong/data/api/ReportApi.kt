package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.Dashboard
import com.example.toko_kelontong.data.model.ImportResult
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ReportSummary
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ReportApi {

    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiResponse<Dashboard>>

    /** Boleh dipanggil kasir juga (Beranda kasir menampilkan jumlahnya). */
    @GET("produk/stok-menipis")
    suspend fun getLowStock(): Response<ApiResponse<List<Product>>>

    @GET("laporan/ringkasan")
    suspend fun getSummary(
        @Query("dari") from: String?,
        @Query("sampai") to: String?,
    ): Response<ApiResponse<ReportSummary>>

    @Streaming
    @GET("laporan/ekspor")
    suspend fun exportReport(
        @Query("dari") from: String?,
        @Query("sampai") to: String?,
        @Query("format") format: String,
    ): Response<ResponseBody>

    @Streaming
    @GET("produk/impor/template")
    suspend fun importTemplate(@Query("format") format: String): Response<ResponseBody>

    @Multipart
    @POST("produk/impor")
    suspend fun importProducts(@Part file: MultipartBody.Part): Response<ApiResponse<ImportResult>>
}
