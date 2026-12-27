package com.example.toko_kelontong.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.model.PageMeta
import com.example.toko_kelontong.data.model.Product

data class ProductFilter(
    val search: String = "",
    val categoryId: Int? = null,
    val status: StatusStok = StatusStok.Semua,
    val ketersediaan: Ketersediaan = Ketersediaan.Semua,
)

/** Urutan daftar produk (parameter `urut` di GET /produk). */
enum class ProductSort(val query: String?) {
    Name(null),
    Newest("terbaru"),
    HargaNaik("harga_naik"),
    HargaTurun("harga_turun"),
    StokSedikit("stok"),
    Terlaris("terlaris"),
}

/** Filter status stok (parameter `status`). */
enum class StatusStok(val query: String?, val label: String) {
    Semua(null, "Semua"),
    Menipis("menipis", "Menipis"),
    Habis("habis", "Habis"),
    Kedaluwarsa("kedaluwarsa", "Segera kedaluwarsa"),
}

/** Filter layar kasir (parameter `ketersediaan`). */
enum class Ketersediaan(val query: String?) {
    Semua(null),
    BisaDijual("bisa_dijual"),
    DiKeranjang("di_keranjang"),
}

class ApiException(message: String) : Exception(message)

class ProductPagingSource(
    private val api: CatalogApi,
    private val filter: ProductFilter,
    private val sort: ProductSort = ProductSort.Name,
    private val onTotal: (PageMeta) -> Unit = {},
) : PagingSource<Int, Product>() {

    private val penyaring = PenyaringGanda<Product> { it.id }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val page = params.key ?: FIRST_PAGE
        val result = safeRequest {
            api.getProducts(
                search = filter.search.trim().ifEmpty { null },
                categoryId = filter.categoryId,
                page = page,
                perPage = PAGE_SIZE,
                sort = sort.query,
                status = filter.status.query,
                ketersediaan = filter.ketersediaan.query,
            )
        }
        return when (result) {
            is ApiResult.Error -> failure(result.message)
            is ApiResult.Success -> result.data?.let { body ->
                onTotal(body.meta)
                LoadResult.Page(
                    data = penyaring.saring(page, body.data),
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
