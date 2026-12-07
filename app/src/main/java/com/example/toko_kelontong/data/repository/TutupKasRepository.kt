package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.TutupKasApi
import com.example.toko_kelontong.data.model.TutupKas
import com.example.toko_kelontong.data.model.TutupKasHariIni
import com.example.toko_kelontong.data.model.TutupKasInput

class TutupKasRepository(private val api: TutupKasApi) {

    suspend fun hariIni(): ApiResult<TutupKasHariIni> = safeApiCall { api.hariIni() }

    suspend fun riwayat(hari: Int = 7): ApiResult<List<TutupKas>> =
        when (val hasil = safeRequest { api.riwayat(hari) }) {
            is ApiResult.Success -> ApiResult.Success(hasil.data?.data.orEmpty(), null)
            is ApiResult.Error -> hasil
        }

    suspend fun simpan(input: TutupKasInput): ApiResult<TutupKas> = safeApiCall { api.simpan(input) }
}
