package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.DaftarTutupKas
import com.example.toko_kelontong.data.model.TutupKas
import com.example.toko_kelontong.data.model.TutupKasHariIni
import com.example.toko_kelontong.data.model.TutupKasInput
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Tutup kas harian. Pemilik dan kasir sama-sama boleh. */
interface TutupKasApi {

    @GET("tutup-kas/hari-ini")
    suspend fun hariIni(): Response<ApiResponse<TutupKasHariIni>>

    /** Hari-hari sebelum hari ini. Kasir hanya mendapat yang ia tutup sendiri. */
    @GET("tutup-kas")
    suspend fun riwayat(@Query("hari") hari: Int = 7): Response<DaftarTutupKas>

    /** 201 kalau baru, 200 kalau hitung ulang. */
    @POST("tutup-kas")
    suspend fun simpan(@Body body: TutupKasInput): Response<ApiResponse<TutupKas>>
}
