package com.example.toko_kelontong.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.toko_kelontong.data.api.TransactionApi
import com.example.toko_kelontong.data.model.HistoryRange
import com.example.toko_kelontong.data.model.HistoryRow
import com.example.toko_kelontong.data.model.HistorySummary

data class HistoryFilter(
    val range: HistoryRange = HistoryRange.TODAY,
    val search: String = "",
)

class HistoryPagingSource(
    private val api: TransactionApi,
    private val filter: HistoryFilter,
    private val onSummary: (HistorySummary) -> Unit = {},
) : PagingSource<Int, HistoryRow>() {

    private val penyaring = PenyaringGanda<HistoryRow> { it.id }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, HistoryRow> {
        val page = params.key ?: FIRST_PAGE
        val result = safeRequest {
            api.getHistory(
                rentang = filter.range.query,
                query = filter.search.trim().ifEmpty { null },
                page = page,
                perPage = PAGE_SIZE,
            )
        }
        return when (result) {
            is ApiResult.Error -> failure(result.message)
            is ApiResult.Success -> result.data?.let { body ->
                // Ringkasan sama untuk semua halaman, cukup diambil dari halaman pertama.
                if (page == FIRST_PAGE) onSummary(body.ringkasan)
                LoadResult.Page(
                    data = penyaring.saring(page, body.data),
                    prevKey = null,
                    nextKey = (page + 1).takeIf { page < body.meta.lastPage },
                )
            } ?: failure("Respons server kosong.")
        }
    }

    override fun getRefreshKey(state: PagingState<Int, HistoryRow>): Int? = null

    private fun failure(message: String) = LoadResult.Error<Int, HistoryRow>(ApiException(message))

    companion object {
        const val PAGE_SIZE = 20
        private const val FIRST_PAGE = 1
    }
}
