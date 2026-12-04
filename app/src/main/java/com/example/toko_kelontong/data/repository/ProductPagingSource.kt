package com.example.toko_kelontong.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.Product

data class ProductFilter(
    val search: String = "",
    val categoryId: Int? = null,
)

enum class ProductSort(val query: String?) {
    Name(null),
    Newest("terbaru"),
}

class ApiException(message: String) : Exception(message)

class ProductPagingSource(
    private val api: CatalogApi,
    private val filter: ProductFilter,
    private val sort: ProductSort = ProductSort.Name,
    private val onTotal: (Int) -> Unit = {},
) : PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val page = params.key ?: FIRST_PAGE
        val result = safeRequest {
            api.getProducts(
                search = filter.search.trim().ifEmpty { null },
                categoryId = filter.categoryId,
                page = page,
                perPage = PAGE_SIZE,
                sort = sort.query,
            )
        }
        return when (result) {
            is ApiResult.Error -> failure(result.message)
            is ApiResult.Success -> result.data?.let { body ->
                onTotal(body.meta.total)
                LoadResult.Page(
                    data = body.data,
                    prevKey = (page - 1).takeIf { page > FIRST_PAGE },
                    nextKey = (page + 1).takeIf { page < body.meta.lastPage },
                )
            } ?: failure("Respons server kosong.")
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? = null

    private fun failure(message: String) = LoadResult.Error<Int, Product>(ApiException(message))

    companion object {
        const val PAGE_SIZE = 20
        private const val FIRST_PAGE = 1
    }
}
