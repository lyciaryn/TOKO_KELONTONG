package com.example.toko_kelontong

import androidx.paging.PagingSource
import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.PageMeta
import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ProductPage
import com.example.toko_kelontong.data.repository.ProductFilter
import com.example.toko_kelontong.data.repository.ProductPagingSource
import com.example.toko_kelontong.data.repository.ProductSort
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response
import java.lang.reflect.Proxy

class ProductPagingSourceTest {

    @Test
    fun load_hasNextPage_returnsNextKeyAndSendsTrimmedFilter() = runTest {
        val api = FakeCatalogApi(Response.success(page(current = 1, last = 3)))

        val result = load(api, ProductFilter(search = "  gula ", categoryId = 2)) as PagingSource.LoadResult.Page

        assertEquals(2, result.nextKey)
        assertEquals("gula", api.lastSearch)
        assertEquals(2, api.lastCategoryId)
    }

    @Test
    fun load_lastPage_stopsPaginationAndOmitsBlankSearch() = runTest {
        val api = FakeCatalogApi(Response.success(page(current = 1, last = 1)))

        val result = load(api, ProductFilter(search = "   ")) as PagingSource.LoadResult.Page

        assertNull(result.nextKey)
        assertNull(api.lastSearch)
    }

    @Test
    fun load_middlePage_returnsPreviousAndNextKeys() = runTest {
        val api = FakeCatalogApi(Response.success(page(current = 2, last = 3)))
        val params = PagingSource.LoadParams.Append(key = 2, loadSize = 20, placeholdersEnabled = false)

        val result = ProductPagingSource(api, ProductFilter()).load(params) as PagingSource.LoadResult.Page

        assertEquals(1, result.prevKey)
        assertEquals(3, result.nextKey)
    }

    @Test
    fun load_newestSort_sendsSortAndReportsTotal() = runTest {
        val api = FakeCatalogApi(Response.success(page(current = 1, last = 1, total = 18)))
        var total = 0
        val source = ProductPagingSource(api, ProductFilter(), ProductSort.Newest) { total = it.total }

        source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

        assertEquals("terbaru", api.lastSort)
        assertEquals(18, total)
    }

    @Test
    fun load_serverError_returnsMessageFromServer() = runTest {
        val body = """{"message":"Sesi berakhir."}""".toResponseBody()
        val api = FakeCatalogApi(Response.error(401, body))

        val result = load(api, ProductFilter()) as PagingSource.LoadResult.Error

        assertEquals("Sesi berakhir.", result.throwable.message)
    }

    private suspend fun load(api: CatalogApi, filter: ProductFilter) =
        ProductPagingSource(api, filter).load(
            PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false),
        )

    private fun page(current: Int, last: Int, total: Int = 1) =
        ProductPage(listOf(Product(id = 1)), PageMeta(current, last, total))

    private class FakeCatalogApi(
        private val response: Response<ProductPage>,
    ) : CatalogApi by unsupportedApi() {
        var lastSearch: String? = null
        var lastCategoryId: Int? = null
        var lastSort: String? = null

        override suspend fun getProducts(
            search: String?,
            categoryId: Int?,
            page: Int,
            perPage: Int,
            sort: String?,
            status: String?,
            ketersediaan: String?,
        ): Response<ProductPage> {
            lastSearch = search
            lastCategoryId = categoryId
            lastSort = sort
            return response
        }
    }
}

private fun unsupportedApi(): CatalogApi = Proxy.newProxyInstance(
    CatalogApi::class.java.classLoader,
    arrayOf(CatalogApi::class.java),
) { _, method, _ -> throw UnsupportedOperationException(method.name) } as CatalogApi
