package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.ReportApi
import com.example.toko_kelontong.data.api.TokoApi
import com.example.toko_kelontong.data.api.TutupKasApi
import com.example.toko_kelontong.data.model.Beranda
import com.example.toko_kelontong.data.model.RentangBeranda
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Data tab Beranda. Pemilik dan kasir memakai endpoint yang sama; server yang membedakan isinya. */
class HomeRepository(
    private val reportApi: ReportApi,
    private val tokoApi: TokoApi,
    private val tutupKasApi: TutupKasApi,
    private val notifikasiRepository: NotifikasiRepository,
) {

    /**
     * Angka Beranda untuk [rentang] dihitung server dalam satu panggilan. Status toko, tutup kas
     * hari ini, dan jumlah notifikasi belum dibaca diambil bersamaan (async); kalau salah satunya
     * gagal, Beranda tetap tampil tanpa bagian itu.
     */
    suspend fun beranda(rentang: RentangBeranda): ApiResult<Beranda> = coroutineScope {
        val berandaCall = async { safeApiCall { reportApi.getBeranda(rentang.kunci, rentang.dari, rentang.sampai) } }
        val statusCall = async { safeApiCall { tokoApi.status() } }
        val tutupKasCall = async { safeApiCall { tutupKasApi.hariIni() } }
        val belumDibacaCall = async { notifikasiRepository.jumlahBelumDibaca() }

        when (val beranda = berandaCall.await()) {
            is ApiResult.Error -> beranda
            is ApiResult.Success -> ApiResult.Success(
                beranda.data?.copy(
                    status = (statusCall.await() as? ApiResult.Success)?.data,
                    tutupKas = (tutupKasCall.await() as? ApiResult.Success)?.data,
                    belumDibaca = (belumDibacaCall.await() as? ApiResult.Success)?.data ?: 0,
                ),
                beranda.message,
            )
        }
    }
}
