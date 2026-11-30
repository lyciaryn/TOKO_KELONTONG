package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.CategoryList

class CategoryRepository(private val api: CatalogApi) {
    suspend fun getAll(): ApiResult<CategoryList> = safeRequest { api.getCategories() }
}
