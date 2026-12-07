package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.NotifikasiApi
import com.example.toko_kelontong.data.model.BacaSemuaNotifikasi
import com.example.toko_kelontong.data.model.DaftarNotifikasi
import com.example.toko_kelontong.data.model.Notifikasi

class NotifikasiRepository(private val api: NotifikasiApi) {

    /** [hanyaBelumDibaca] = filter "Belum dibaca" di layar. */
    suspend fun daftar(halaman: Int, hanyaBelumDibaca: Boolean): ApiResult<DaftarNotifikasi> =
        safeRequest { api.daftar(belumDibaca = if (hanyaBelumDibaca) 1 else null, halaman = halaman, perHalaman = PER_HALAMAN) }

    /** Untuk angka di lonceng tab Akun: cukup minta 1 baris, yang dipakai jumlah_belum_dibaca. */
    suspend fun jumlahBelumDibaca(): ApiResult<Int> =
        when (val hasil = safeRequest { api.daftar(perHalaman = 1) }) {
            is ApiResult.Success -> ApiResult.Success(hasil.data?.jumlahBelumDibaca ?: 0, null)
            is ApiResult.Error -> hasil
        }

    suspend fun baca(idNotifikasi: Int): ApiResult<Notifikasi> = safeApiCall { api.baca(idNotifikasi) }

    suspend fun bacaSemua(): ApiResult<BacaSemuaNotifikasi> = safeRequest { api.bacaSemua() }

    companion object {
        const val PER_HALAMAN = 20
    }
}
