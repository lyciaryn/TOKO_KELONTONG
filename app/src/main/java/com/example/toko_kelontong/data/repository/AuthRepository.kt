package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.AuthApi
import com.example.toko_kelontong.data.local.SessionManager
import com.example.toko_kelontong.data.model.AuthData
import com.example.toko_kelontong.data.model.LoginRequest
import com.example.toko_kelontong.data.model.RegisterRequest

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
    ): ApiResult<AuthData> {
        val result = safeApiCall {
            api.register(RegisterRequest(nama, email, noHp.ifBlank { null }, password, konfirmasi))
        }
        return saveIfSuccess(result)
    }

    suspend fun logout() {
        safeApiCall { api.logout() }
        session.clear()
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
