package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.ReportApi
import com.example.toko_kelontong.data.api.TransactionApi
import com.example.toko_kelontong.data.model.CashierHome
import com.example.toko_kelontong.data.model.Dashboard
import com.example.toko_kelontong.data.model.HistoryRange
import com.example.toko_kelontong.data.model.HistorySummary
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Data untuk tab Beranda. Pemilik dan kasir memakai sumber yang berbeda. */
class HomeRepository(
    private val reportApi: ReportApi,
    private val transactionApi: TransactionApi,
) {

    /** Pemilik: semua angka sudah dihitung server dalam satu panggilan. */
    suspend fun ownerHome(): ApiResult<Dashboard> = safeApiCall { reportApi.getDashboard() }

    /**
     * Kasir tidak boleh membuka /dashboard, jadi datanya dirangkai dari tiga panggilan
     * yang dijalankan bersamaan (async), lalu ditunggu semuanya (await).
     */
    suspend fun cashierHome(): ApiResult<CashierHome> = coroutineScope {
        val todayCall = async { safeRequest { transactionApi.getHistory(HistoryRange.TODAY.query, perPage = 1) } }
        val recentCall = async { safeRequest { transactionApi.getHistory(HistoryRange.MONTH.query, perPage = RECENT_COUNT) } }
        val lowStockCall = async { safeApiCall { reportApi.getLowStock() } }

        val today = todayCall.await()
        val recent = recentCall.await()
        val lowStock = lowStockCall.await()

        // Kalau salah satu gagal, tampilkan pesan error yang pertama.
        listOf(today, recent, lowStock).filterIsInstance<ApiResult.Error>().firstOrNull()?.let {
            return@coroutineScope it
        }

        ApiResult.Success(
            CashierHome(
                today = (today as ApiResult.Success).data?.ringkasan ?: HistorySummary(),
                recent = (recent as ApiResult.Success).data?.data.orEmpty(),
                lowStockCount = (lowStock as ApiResult.Success).data.orEmpty().size,
            ),
            null,
        )
    }

    private companion object {
        const val RECENT_COUNT = 4
    }
}
