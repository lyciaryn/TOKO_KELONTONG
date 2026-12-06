package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.JamOperasional
import com.example.toko_kelontong.data.model.ProfilToko
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.UbahJamOperasionalRequest
import com.example.toko_kelontong.data.model.UbahProfilTokoRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part

/** Endpoint Pengaturan toko. GET boleh untuk semua akun; mengubah khusus pemilik (kasir dapat 403). */
interface TokoApi {

    @GET("toko")
    suspend fun profil(): Response<ApiResponse<ProfilToko>>

    @PUT("toko")
    suspend fun ubahProfil(@Body body: UbahProfilTokoRequest): Response<ApiResponse<ProfilToko>>

    @Multipart
    @POST("toko/logo")
    suspend fun unggahLogo(@Part logo: MultipartBody.Part): Response<ApiResponse<ProfilToko>>

    @DELETE("toko/logo")
    suspend fun hapusLogo(): Response<ApiResponse<ProfilToko>>

    @GET("toko/jam-operasional")
    suspend fun jamOperasional(): Response<ApiResponse<JamOperasional>>

    @PUT("toko/jam-operasional")
    suspend fun ubahJamOperasional(@Body body: UbahJamOperasionalRequest): Response<ApiResponse<JamOperasional>>

    @GET("toko/status")
    suspend fun status(): Response<ApiResponse<StatusToko>>
}
