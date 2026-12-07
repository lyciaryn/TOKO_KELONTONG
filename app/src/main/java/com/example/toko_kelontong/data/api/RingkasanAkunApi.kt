package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.StatusToko
import retrofit2.Response
import retrofit2.http.GET

/** Data kecil yang ditampilkan di layar Akun: status toko. Jumlah notifikasi ada di [NotifikasiApi]. */
interface RingkasanAkunApi {

    @GET("toko/status")
    suspend fun statusToko(): Response<ApiResponse<StatusToko>>
}
