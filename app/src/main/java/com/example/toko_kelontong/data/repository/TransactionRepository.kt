package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.TransactionApi
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.model.TransactionRequest

class TransactionRepository(private val api: TransactionApi) {
    suspend fun getAll(page: Int = 1): ApiResult<List<Transaction>> =
        safeApiCall { api.getTransactions(page) }

    suspend fun getDetail(id: Int) = safeApiCall { api.getTransaction(id) }
    suspend fun create(body: TransactionRequest) = safeApiCall { api.createTransaction(body) }
}
