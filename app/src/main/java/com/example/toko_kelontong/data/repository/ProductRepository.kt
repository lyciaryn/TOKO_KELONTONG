package com.example.toko_kelontong.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.PickedImage
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ProductInput
import com.example.toko_kelontong.data.model.Satuan
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProductRepository(
    private val api: CatalogApi,
    private val changes: CatalogChanges,
) {
    val version = changes.version

    fun consumeRequestedCategory(): Int? = changes.consumeRequestedCategory()

    fun products(
        filter: ProductFilter,
        sort: ProductSort = ProductSort.Name,
        onTotal: (Int) -> Unit = {},
    ): Flow<PagingData<Product>> = Pager(
        config = PagingConfig(
            pageSize = ProductPagingSource.PAGE_SIZE,
            initialLoadSize = ProductPagingSource.PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false,
            maxSize = MAX_CACHED_ITEMS,
        ),
        pagingSourceFactory = { ProductPagingSource(api, filter, sort, onTotal) },
    ).flow

    suspend fun get(id: Int): ApiResult<Product> = safeApiCall { api.getProduct(id) }

    suspend fun units(): ApiResult<List<Satuan>> = safeApiCall { api.getUnits() }

    suspend fun create(input: ProductInput): ApiResult<Product> =
        safeApiCall { api.createProduct(input) }.notifying(changes)

    suspend fun update(id: Int, input: ProductInput): ApiResult<Product> =
        safeApiCall { api.updateProduct(id, input) }.notifying(changes)

    suspend fun delete(id: Int): ApiResult<Unit> =
        safeApiCall { api.deleteProduct(id) }.notifying(changes)

    suspend fun uploadPhoto(id: Int, image: PickedImage): ApiResult<Product> {
        val body = image.bytes.toRequestBody(image.mimeType.toMediaType())
        val part = MultipartBody.Part.createFormData(PHOTO_PART, image.fileName, body)
        return safeApiCall { api.uploadProductPhoto(id, part) }.notifying(changes)
    }

    suspend fun removePhoto(id: Int): ApiResult<Product> =
        safeApiCall { api.deleteProductPhoto(id) }.notifying(changes)

    private companion object {
        const val PHOTO_PART = "foto"
        const val PREFETCH_DISTANCE = 5
        const val MAX_CACHED_ITEMS = ProductPagingSource.PAGE_SIZE * 5
    }
}
