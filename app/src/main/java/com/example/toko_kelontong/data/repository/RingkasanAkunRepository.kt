package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.RingkasanAkunApi
import com.example.toko_kelontong.data.model.StatusToko

class RingkasanAkunRepository(
    private val api: RingkasanAkunApi,
    private val notifikasi: NotifikasiRepository,
) {

    suspend fun statusToko(): ApiResult<StatusToko> = safeApiCall { api.statusToko() }

    /** Jumlah notifikasi yang belum dibaca (dari semua halaman), atau error kalau gagal dimuat. */
    suspend fun jumlahBelumDibaca(): ApiResult<Int> = notifikasi.jumlahBelumDibaca()
}
