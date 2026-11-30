package com.example.toko_kelontong.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.Product
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val api: CatalogApi) {
    fun products(filter: ProductFilter): Flow<PagingData<Product>> = Pager(
        config = PagingConfig(
            pageSize = ProductPagingSource.PAGE_SIZE,
            initialLoadSize = ProductPagingSource.PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { ProductPagingSource(api, filter) },
    ).flow
}
