package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.AuthData
import com.example.toko_kelontong.data.model.GantiPasswordRequest
import com.example.toko_kelontong.data.model.LoginRequest
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.data.model.PreferensiNotifikasiData
import com.example.toko_kelontong.data.model.PreferensiNotifikasiRequest
import com.example.toko_kelontong.data.model.RegisterRequest
import com.example.toko_kelontong.data.model.UbahProfilRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<Pengguna>>

    @PATCH("auth/profil")
    suspend fun ubahProfil(@Body body: UbahProfilRequest): Response<ApiResponse<Pengguna>>

    @PUT("auth/password")
    suspend fun gantiPassword(@Body body: GantiPasswordRequest): Response<ApiResponse<Unit>>

    @PATCH("auth/notifikasi")
    suspend fun ubahPreferensiNotifikasi(
        @Body body: PreferensiNotifikasiRequest,
    ): Response<ApiResponse<PreferensiNotifikasiData>>
}
