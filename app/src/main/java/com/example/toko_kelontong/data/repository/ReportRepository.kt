package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.ReportApi
import com.example.toko_kelontong.data.model.Dashboard
import com.example.toko_kelontong.data.model.ImportResult
import com.example.toko_kelontong.data.model.ReportSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class ReportRepository(
    private val api: ReportApi,
    private val changes: CatalogChanges,
) {

    suspend fun getDashboard(): ApiResult<Dashboard> = safeApiCall { api.getDashboard() }

    suspend fun getSummary(from: String?, to: String?): ApiResult<ReportSummary> =
        safeApiCall { api.getSummary(from, to) }

    /** Mengunduh laporan sebagai byte; penyimpanan ke berkas dilakukan oleh layar. */
    suspend fun export(from: String?, to: String?, format: String): ApiResult<ByteArray> =
        download { api.exportReport(from, to, format) }

    suspend fun importTemplate(format: String): ApiResult<ByteArray> =
        download { api.importTemplate(format) }

    private suspend fun download(request: suspend () -> Response<ResponseBody>): ApiResult<ByteArray> =
        when (val result = safeRequest(request)) {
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
