package com.example.toko_kelontong.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CatalogChanges {

    private val _version = MutableStateFlow(0)
    val version: StateFlow<Int> = _version.asStateFlow()

    fun notifyChanged() = _version.update { it + 1 }

    private var requestedCategory: Int? = null

    fun requestCategory(categoryId: Int) {
        requestedCategory = categoryId
    }

    fun consumeRequestedCategory(): Int? = requestedCategory.also { requestedCategory = null }
}

internal fun <T> ApiResult<T>.notifying(changes: CatalogChanges): ApiResult<T> = also {
    if (it is ApiResult.Success) changes.notifyChanged()
}
