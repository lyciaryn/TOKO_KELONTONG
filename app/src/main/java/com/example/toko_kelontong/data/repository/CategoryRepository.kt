package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.Category
import com.example.toko_kelontong.data.model.CategoryInput
import com.example.toko_kelontong.data.model.CategoryList

class CategoryRepository(
    private val api: CatalogApi,
    private val changes: CatalogChanges,
) {
    val version = changes.version

    suspend fun getAll(): ApiResult<CategoryList> = safeRequest { api.getCategories() }

    suspend fun create(input: CategoryInput): ApiResult<Category> =
        safeApiCall { api.createCategory(input) }.notifying(changes)

    suspend fun update(id: Int, input: CategoryInput): ApiResult<Category> =
        safeApiCall { api.updateCategory(id, input) }.notifying(changes)

    suspend fun delete(id: Int): ApiResult<Unit> =
        safeApiCall { api.deleteCategory(id) }.notifying(changes)
}
