package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.repository.ApiResult
import com.example.toko_kelontong.data.repository.asJsonNumber
import com.example.toko_kelontong.data.repository.safeApiCall
import com.example.toko_kelontong.data.repository.safeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ApiResultTest {

    private fun errorResponse(code: Int, body: String = "") =
        Response.error<ApiResponse<String>>(code, body.toResponseBody("application/json".toMediaType()))

    @Test
    fun `respons sukses membuka bungkus data dan message`() = runTest {
        val result = safeApiCall { Response.success(ApiResponse(message = "OK", data = "isi")) }
        result as ApiResult.Success
        assertEquals("isi", result.data)
        assertEquals("OK", result.message)
    }

    @Test
    fun `respons sukses tanpa body menghasilkan data null`() = runTest {
        val result = safeApiCall<String> { Response.success(null) }
        result as ApiResult.Success
        assertNull(result.data)
    }

    @Test
    fun `pesan dari server dipakai bila ada`() = runTest {
        val result = safeApiCall { errorResponse(423, """{"message":"Toko sedang tutup."}""") }
        result as ApiResult.Error
        assertEquals("Toko sedang tutup.", result.message)
        assertEquals(423, result.code)
    }

    @Test
    fun `pesan bawaan dipakai bila body kosong`() = runTest {
        val cases = mapOf(
            400 to "Permintaan tidak valid.",
            401 to "Sesi berakhir atau email/password salah.",
            403 to "Anda tidak memiliki akses untuk aksi ini.",
            404 to "Data tidak ditemukan.",
            422 to "Data yang dikirim tidak valid.",
            500 to "Server sedang bermasalah. Coba lagi nanti.",
            503 to "Server sedang bermasalah. Coba lagi nanti.",
            418 to "Gagal (kode 418).",
        )
        cases.forEach { (code, expected) ->
            val result = safeApiCall { errorResponse(code) } as ApiResult.Error
            assertEquals("kode $code", expected, result.message)
        }
    }

    @Test
    fun `error 422 membawa pesan per kolom`() = runTest {
        val body = """{"message":"Data tidak valid","errors":{"uang_diterima":["Uang kurang."]}}"""
        val result = safeApiCall { errorResponse(422, body) } as ApiResult.Error
        assertEquals("Uang kurang.", result.fieldErrors["uang_diterima"])
    }

    @Test
    fun `IOException diubah jadi pesan koneksi`() = runTest {
        val result = safeRequest<String> { throw IOException("timeout") } as ApiResult.Error
        assertTrue(result.message.startsWith("Tidak dapat terhubung ke server"))
        assertNull(result.code)
    }

    @Test
    fun `exception lain diubah jadi pesan kesalahan umum`() = runTest {
        val result = safeRequest<String> { throw IllegalStateException("rusak") } as ApiResult.Error
        assertEquals("Terjadi kesalahan: rusak", result.message)
    }

    @Test(expected = CancellationException::class)
    fun `pembatalan coroutine tidak ditelan`() = runTest {
        safeRequest<String> { throw CancellationException("batal") }
    }

    @Test
    fun `asJsonNumber mengirim angka bulat sebagai Long`() {
        assertEquals(3L, 3.0.asJsonNumber())
        assertEquals(0.5, 0.5.asJsonNumber())
    }
}
