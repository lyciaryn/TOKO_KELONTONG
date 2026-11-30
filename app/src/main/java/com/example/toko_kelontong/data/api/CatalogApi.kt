package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.model.ProductPage
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface CatalogApi {

    @GET("kategori")
    suspend fun getCategories(): Response<CategoryList>

    @GET("produk")
    suspend fun getProducts(
        @Query("q") search: String?,
        @Query("id_kategori") categoryId: Int?,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
    ): Response<ProductPage>
}
