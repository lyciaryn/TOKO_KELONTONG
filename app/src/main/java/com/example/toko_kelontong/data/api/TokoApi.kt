package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.AturanToko
import com.example.toko_kelontong.data.model.JamOperasional
import com.example.toko_kelontong.data.model.PengaturanPembayaran
import com.example.toko_kelontong.data.model.ProfilToko
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.UbahJamOperasionalRequest
import com.example.toko_kelontong.data.model.UbahMetodePembayaranRequest
import com.example.toko_kelontong.data.model.UbahProfilTokoRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

/** Endpoint Pengaturan toko. GET boleh untuk semua akun; mengubah khusus pemilik (kasir dapat 403). */
interface TokoApi {

    @GET("toko")
    suspend fun profil(): Response<ApiResponse<ProfilToko>>

    @PUT("toko")
    suspend fun ubahProfil(@Body body: UbahProfilTokoRequest): Response<ApiResponse<ProfilToko>>

    @Multipart
    @POST("toko/logo")
    suspend fun unggahLogo(@Part logo: MultipartBody.Part): Response<ApiResponse<ProfilToko>>

    @DELETE("toko/logo")
    suspend fun hapusLogo(): Response<ApiResponse<ProfilToko>>

    @GET("toko/jam-operasional")
    suspend fun jamOperasional(): Response<ApiResponse<JamOperasional>>

    @PUT("toko/jam-operasional")
    suspend fun ubahJamOperasional(@Body body: UbahJamOperasionalRequest): Response<ApiResponse<JamOperasional>>

    // Stok minimum bawaan & batas transaksi besar (khusus pemilik)

    @GET("toko/aturan")
    suspend fun aturan(): Response<ApiResponse<AturanToko>>

    @PUT("toko/aturan")
    suspend fun ubahAturan(@Body body: AturanToko): Response<ApiResponse<AturanToko>>

    @GET("toko/status")
    suspend fun status(): Response<ApiResponse<StatusToko>>

    // Metode pembayaran & QRIS (khusus pemilik; kasir membaca hasilnya lewat GET pembayaran/metode)

    @GET("toko/pembayaran")
    suspend fun pembayaran(): Response<ApiResponse<PengaturanPembayaran>>

    @PUT("toko/pembayaran")
    suspend fun ubahPembayaran(@Body body: UbahMetodePembayaranRequest): Response<ApiResponse<PengaturanPembayaran>>

    @Multipart
    @POST("toko/qris")
    suspend fun pasangQris(
        @Part gambar: MultipartBody.Part,
        @Part("payload_qr") payloadQr: RequestBody,
        @Part("nama_qris") namaQris: RequestBody,
        @Part("dipakai_di_kasir") dipakaiDiKasir: RequestBody,
    ): Response<ApiResponse<PengaturanPembayaran>>

    @PATCH("toko/qris/{id}/pakai")
    suspend fun pakaiQris(@Path("id") idQris: Int): Response<ApiResponse<PengaturanPembayaran>>

    @DELETE("toko/qris/{id}")
    suspend fun copotQris(@Path("id") idQris: Int): Response<ApiResponse<PengaturanPembayaran>>
}
