package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.DaftarStokMasuk
import com.example.toko_kelontong.data.model.HasilIsiStok
import com.example.toko_kelontong.data.model.StokMasukInput
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Isi stok produk dan riwayatnya (khusus pemilik). */
interface StokMasukApi {

    @GET("produk/{id}/stok-masuk")
    suspend fun riwayat(
        @Path("id") idProduk: Int,
        @Query("per_page") perHalaman: Int = 5,
    ): Response<DaftarStokMasuk>

    @POST("produk/{id}/stok-masuk")
    suspend fun isi(@Path("id") idProduk: Int, @Body body: StokMasukInput): Response<ApiResponse<HasilIsiStok>>
}
