package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.ReportApi
import com.example.toko_kelontong.data.model.ReportSummary

class ReportRepository(private val api: ReportApi) {
    suspend fun getSummary(from: String? = null, to: String? = null): ApiResult<ReportSummary> =
        safeApiCall { api.getReportSummary(from, to) }
}
