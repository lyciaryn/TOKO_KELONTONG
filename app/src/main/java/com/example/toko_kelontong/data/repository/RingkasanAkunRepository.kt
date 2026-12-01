package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.RingkasanAkunApi
import com.example.toko_kelontong.data.model.StatusToko

class RingkasanAkunRepository(private val api: RingkasanAkunApi) {

    suspend fun statusToko(): ApiResult<StatusToko> = safeApiCall { api.statusToko() }

    /** Jumlah notifikasi yang belum dibaca, atau error kalau gagal dimuat. */
    suspend fun jumlahBelumDibaca(): ApiResult<Int> =
        when (val hasil = safeApiCall { api.notifikasi() }) {
            is ApiResult.Success -> ApiResult.Success(hasil.data.orEmpty().count { !it.dibaca }, hasil.message)
            is ApiResult.Error -> hasil
        }
}
