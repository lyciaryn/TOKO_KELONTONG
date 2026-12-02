package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.data.model.UnitInput

class UnitRepository(
    private val api: CatalogApi,
    private val changes: CatalogChanges,
) {
    val version = changes.version

    suspend fun getAll(): ApiResult<List<Satuan>> = safeApiCall { api.getUnits() }

    suspend fun create(input: UnitInput): ApiResult<Satuan> =
        safeApiCall { api.createUnit(input) }.notifying(changes)

    suspend fun update(id: Int, input: UnitInput): ApiResult<Satuan> =
        safeApiCall { api.updateUnit(id, input) }.notifying(changes)

    suspend fun delete(id: Int): ApiResult<Unit> =
        safeApiCall { api.deleteUnit(id) }.notifying(changes)
}
