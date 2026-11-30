package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.model.ApiResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T?, val message: String?) : ApiResult<T>
    data class Error(
        val message: String,
        val code: Int? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : ApiResult<Nothing>
}

private val gson = Gson()

suspend fun <T> safeRequest(block: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = block()
        if (response.isSuccessful) {
            ApiResult.Success(response.body(), null)
        } else {
            val error = parseErrorBody(response.errorBody()?.string())
            ApiResult.Error(
                message = error.message ?: pesanBawaan(response.code()),
                code = response.code(),
                fieldErrors = error.fieldErrors,
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi dan alamat server.")
    } catch (e: Exception) {
        ApiResult.Error("Terjadi kesalahan: ${e.message ?: "tidak diketahui"}")
    }
}

suspend fun <T> safeApiCall(block: suspend () -> Response<ApiResponse<T>>): ApiResult<T> =
    when (val result = safeRequest(block)) {
        is ApiResult.Success -> ApiResult.Success(result.data?.data, result.data?.message)
        is ApiResult.Error -> result
    }

private fun pesanBawaan(code: Int): String {
    return when (code) {
        400 -> "Permintaan tidak valid."
        401 -> "Sesi berakhir atau email/password salah."
        403 -> "Anda tidak memiliki akses untuk aksi ini."
        404 -> "Data tidak ditemukan."
        422 -> "Data yang dikirim tidak valid."
        in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
        else -> "Gagal (kode $code)."
    }
}

data class ErrorBody(val message: String?, val fieldErrors: Map<String, String>)

fun parseErrorBody(json: String?): ErrorBody {
    if (json.isNullOrBlank()) return ErrorBody(null, emptyMap())
    return try {
        val body = gson.fromJson(json, ApiResponse::class.java)
        val perKolom = body?.errors.orEmpty()
            .mapNotNull { (kolom, pesan) -> pesan.firstOrNull()?.let { kolom to it } }
            .toMap()
        ErrorBody(body?.message, perKolom)
    } catch (_: Exception) {
        ErrorBody(null, emptyMap())
    }
}