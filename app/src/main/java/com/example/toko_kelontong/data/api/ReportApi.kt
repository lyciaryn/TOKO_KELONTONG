package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.Beranda
import com.example.toko_kelontong.data.model.ImportResult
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

    /** Beranda pemilik & kasir. [dari]/[sampai] hanya untuk rentang "kustom". */
    @GET("beranda")
    suspend fun getBeranda(
        @Query("rentang") rentang: String,
        @Query("dari") dari: String? = null,
        @Query("sampai") sampai: String? = null,
    ): Response<ApiResponse<Beranda>>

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
