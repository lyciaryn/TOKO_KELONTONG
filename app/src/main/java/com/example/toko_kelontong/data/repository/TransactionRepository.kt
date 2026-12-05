package com.example.toko_kelontong.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.toko_kelontong.data.api.TransactionApi
import com.example.toko_kelontong.data.model.HistoryRow
import com.example.toko_kelontong.data.model.HistorySummary
import com.example.toko_kelontong.data.model.TransactionRequest
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val api: TransactionApi) {

    fun history(
        filter: HistoryFilter,
        onSummary: (HistorySummary) -> Unit = {},
    ): Flow<PagingData<HistoryRow>> = Pager(
        config = PagingConfig(
            pageSize = HistoryPagingSource.PAGE_SIZE,
            initialLoadSize = HistoryPagingSource.PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { HistoryPagingSource(api, filter, onSummary) },
    ).flow

    suspend fun getDetail(id: Int) = safeApiCall { api.getTransaction(id) }
    suspend fun create(body: TransactionRequest) = safeApiCall { api.createTransaction(body) }
}
