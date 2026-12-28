package com.example.toko_kelontong.data.api

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.Category
import com.example.toko_kelontong.data.model.CategoryInput
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ProductInput
import com.example.toko_kelontong.data.model.ProductPage
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.UnitInput
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogApi {

    @GET("kategori")
    suspend fun getCategories(): Response<CategoryList>

    @POST("kategori")
    suspend fun createCategory(@Body body: CategoryInput): Response<ApiResponse<Category>>

    @PUT("kategori/{id}")
    suspend fun updateCategory(@Path("id") id: Int, @Body body: CategoryInput): Response<ApiResponse<Category>>

    @DELETE("kategori/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("satuan")
    suspend fun getUnits(): Response<ApiResponse<List<Satuan>>>

    @POST("satuan")
    suspend fun createUnit(@Body body: UnitInput): Response<ApiResponse<Satuan>>

    @PUT("satuan/{id}")
    suspend fun updateUnit(@Path("id") id: Int, @Body body: UnitInput): Response<ApiResponse<Satuan>>

    @DELETE("satuan/{id}")
    suspend fun deleteUnit(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("produk")
    suspend fun getProducts(
        @Query("q") search: String?,
        @Query("id_kategori") categoryId: Int?,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
        @Query("urut") sort: String?,
        @Query("status") status: String? = null,
        @Query("ketersediaan") ketersediaan: String? = null,
    ): Response<ProductPage>

    @GET("produk/{id}")
    suspend fun getProduct(@Path("id") id: Int): Response<ApiResponse<Product>>

    @POST("produk")
    suspend fun createProduct(@Body body: ProductInput): Response<ApiResponse<Product>>

    @PUT("produk/{id}")
    suspend fun updateProduct(@Path("id") id: Int, @Body body: ProductInput): Response<ApiResponse<Product>>

    @DELETE("produk/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @Multipart
    @POST("produk/{id}/foto")
    suspend fun uploadProductPhoto(
        @Path("id") id: Int,
        @Part foto: MultipartBody.Part,
    ): Response<ApiResponse<Product>>

    @DELETE("produk/{id}/foto")
    suspend fun deleteProductPhoto(@Path("id") id: Int): Response<ApiResponse<Product>>
}
