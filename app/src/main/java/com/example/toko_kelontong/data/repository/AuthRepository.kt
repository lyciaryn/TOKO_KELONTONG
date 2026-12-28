package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.AuthApi
import com.example.toko_kelontong.data.local.SessionManager
import com.example.toko_kelontong.data.model.AuthData
import com.example.toko_kelontong.data.model.GantiPasswordRequest
import com.example.toko_kelontong.data.model.LoginRequest
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.data.model.PreferensiNotifikasiData
import com.example.toko_kelontong.data.model.PreferensiNotifikasiRequest
import com.example.toko_kelontong.data.model.RegisterRequest
import com.example.toko_kelontong.data.model.UbahProfilRequest

class AuthRepository(
    private val api: AuthApi,
    private val session: SessionManager,
) {
    suspend fun login(email: String, password: String): ApiResult<AuthData> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        return saveIfSuccess(result)
    }

    suspend fun register(
        nama: String,
        email: String,
        noHp: String,
        password: String,
        konfirmasi: String,
        namaToko: String? = null,
    ): ApiResult<AuthData> {
        val result = safeApiCall {
            api.register(RegisterRequest(nama, email, noHp.ifBlank { null }, password, konfirmasi, namaToko?.ifBlank { null }))
        }
        return saveIfSuccess(result)
    }

    suspend fun me(): ApiResult<Pengguna> = safeApiCall { api.me() }

    suspend fun ubahProfil(nama: String, noHp: String): ApiResult<Pengguna> {
        val result = safeApiCall { api.ubahProfil(UbahProfilRequest(nama, noHp.ifBlank { null })) }
        if (result is ApiResult.Success) {
            result.data?.let { session.perbaruiPengguna(it) }
        }
        return result
    }

    suspend fun gantiPassword(
        passwordLama: String,
        passwordBaru: String,
        konfirmasi: String,
    ): ApiResult<Unit> = safeApiCall {
        api.gantiPassword(GantiPasswordRequest(passwordLama, passwordBaru, konfirmasi))
    }

    /** Kirim satu atau beberapa pilihan notifikasi, mis. mapOf("tutup_kas" to false). */
    suspend fun ubahPreferensiNotifikasi(perubahan: Map<String, Boolean>): ApiResult<PreferensiNotifikasiData> =
        safeApiCall { api.ubahPreferensiNotifikasi(PreferensiNotifikasiRequest(perubahan)) }

    suspend fun logout() {
        safeApiCall { api.logout() }
        session.clear(pesan = "Anda sudah keluar. Sampai jumpa lagi!")
    }

    private suspend fun saveIfSuccess(result: ApiResult<AuthData>): ApiResult<AuthData> {
        if (result is ApiResult.Success) {
            val data = result.data
                ?: return ApiResult.Error("Respons server tidak berisi data login.")
            session.save(data.token, data.pengguna)
        }
        return result
    }
}
