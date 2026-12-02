package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.ReportApi
import com.example.toko_kelontong.data.model.Dashboard
import com.example.toko_kelontong.data.model.ImportResult
import com.example.toko_kelontong.data.model.ReportSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ReportRepository(
    private val api: ReportApi,
    private val changes: CatalogChanges,
) {

    suspend fun getDashboard(): ApiResult<Dashboard> = safeApiCall { api.getDashboard() }

    suspend fun getSummary(from: String?, to: String?): ApiResult<ReportSummary> =
        safeApiCall { api.getSummary(from, to) }

    /** Mengunduh laporan sebagai byte; penyimpanan ke berkas dilakukan oleh layar. */
    suspend fun export(from: String?, to: String?, format: String): ApiResult<ByteArray> =
        when (val result = safeRequest { api.exportReport(from, to, format) }) {
            is ApiResult.Error -> result
            is ApiResult.Success -> ApiResult.Success(
                withContext(Dispatchers.IO) { result.data?.bytes() ?: ByteArray(0) },
                null,
            )
        }

    suspend fun importProducts(fileName: String, bytes: ByteArray): ApiResult<ImportResult> {
        val body = bytes.toRequestBody("application/octet-stream".toMediaType())
        val part = MultipartBody.Part.createFormData("file", fileName, body)
        return safeApiCall { api.importProducts(part) }.notifying(changes)
    }
}
