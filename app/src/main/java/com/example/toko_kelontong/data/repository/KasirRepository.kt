package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.KasirApi
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.data.model.RegisterRequest
import com.example.toko_kelontong.data.model.ResetPasswordKasirRequest
import com.example.toko_kelontong.data.model.UbahProfilRequest
import com.example.toko_kelontong.data.model.UbahStatusKasirRequest

class KasirRepository(private val api: KasirApi) {

    suspend fun daftar(cari: String = ""): ApiResult<List<Kasir>> =
        safeApiCall { api.daftar(cari.trim().ifBlank { null }) }

    suspend fun tambah(
        nama: String,
        email: String,
        noHp: String,
        password: String,
        konfirmasi: String,
    ): ApiResult<Kasir> = safeApiCall {
        api.tambah(RegisterRequest(nama, email, noHp.ifBlank { null }, password, konfirmasi))
    }

    suspend fun ubah(id: Int, nama: String, noHp: String): ApiResult<Kasir> =
        safeApiCall { api.ubah(id, UbahProfilRequest(nama, noHp.ifBlank { null })) }

    suspend fun ubahStatus(id: Int, aktif: Boolean): ApiResult<Kasir> =
        safeApiCall { api.ubahStatus(id, UbahStatusKasirRequest(if (aktif) "aktif" else "nonaktif")) }

    suspend fun resetPassword(id: Int, passwordBaru: String, konfirmasi: String): ApiResult<Unit> =
        safeApiCall { api.resetPassword(id, ResetPasswordKasirRequest(passwordBaru, konfirmasi)) }

    suspend fun hapus(id: Int): ApiResult<Unit> = safeApiCall { api.hapus(id) }
}
