package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.Kasir
import com.example.toko_kelontong.data.model.RegisterRequest
import com.example.toko_kelontong.data.model.ResetPasswordKasirRequest
import com.example.toko_kelontong.data.model.UbahProfilRequest
import com.example.toko_kelontong.data.model.UbahStatusKasirRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint kelola akun kasir. Semuanya khusus pemilik (kasir akan mendapat 403). */
interface KasirApi {

    @GET("kasir")
    suspend fun daftar(@Query("cari") cari: String?): Response<ApiResponse<List<Kasir>>>

    // Isinya sama persis dengan register (nama, email, no_hp, password, konfirmasi),
    // jadi RegisterRequest dipakai ulang.
    @POST("kasir")
    suspend fun tambah(@Body body: RegisterRequest): Response<ApiResponse<Kasir>>

    // Sama dengan ubah profil: hanya nama dan no_hp.
    @PATCH("kasir/{id}")
    suspend fun ubah(@Path("id") id: Int, @Body body: UbahProfilRequest): Response<ApiResponse<Kasir>>

    @PATCH("kasir/{id}/status")
    suspend fun ubahStatus(
        @Path("id") id: Int,
        @Body body: UbahStatusKasirRequest,
    ): Response<ApiResponse<Kasir>>

    @POST("kasir/{id}/reset-password")
    suspend fun resetPassword(
        @Path("id") id: Int,
        @Body body: ResetPasswordKasirRequest,
    ): Response<ApiResponse<Unit>>

    @DELETE("kasir/{id}")
    suspend fun hapus(@Path("id") id: Int): Response<ApiResponse<Unit>>
}
