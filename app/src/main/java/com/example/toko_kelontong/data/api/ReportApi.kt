package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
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

    @Multipart
    @POST("products/import")
    suspend fun importProducts(
        @Part file: MultipartBody.Part,
    ): Response<ApiResponse<ImportResult>>

    @Streaming
    @GET("reports/export")
    suspend fun exportReport(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("format") format: String = "csv",
    ): Response<ResponseBody>

    @GET("reports/summary")
    suspend fun getReportSummary(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): Response<ApiResponse<ReportSummary>>
}
