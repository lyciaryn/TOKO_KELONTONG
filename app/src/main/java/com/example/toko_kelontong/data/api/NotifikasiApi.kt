package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.BacaSemuaNotifikasi
import com.example.toko_kelontong.data.model.DaftarNotifikasi
import com.example.toko_kelontong.data.model.Notifikasi
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

/** Notifikasi milik akun yang login (pemilik maupun kasir). */
interface NotifikasiApi {

    @GET("notifikasi")
    suspend fun daftar(
        @Query("belum_dibaca") belumDibaca: Int? = null,
        @Query("page") halaman: Int = 1,
        @Query("per_page") perHalaman: Int = 20,
    ): Response<DaftarNotifikasi>

    @PATCH("notifikasi/{id}/baca")
    suspend fun baca(@Path("id") idNotifikasi: Int): Response<ApiResponse<Notifikasi>>

    @PATCH("notifikasi/baca-semua")
    suspend fun bacaSemua(): Response<BacaSemuaNotifikasi>
}
