package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.StokMasukApi
import com.example.toko_kelontong.data.model.HasilIsiStok
import com.example.toko_kelontong.data.model.StokMasuk
import com.example.toko_kelontong.data.model.StokMasukInput

class StokMasukRepository(
    private val api: StokMasukApi,
    private val changes: CatalogChanges,
) {
    suspend fun riwayat(idProduk: Int, jumlah: Int = 5): ApiResult<List<StokMasuk>> =
        when (val hasil = safeRequest { api.riwayat(idProduk, jumlah) }) {
            is ApiResult.Success -> ApiResult.Success(hasil.data?.data.orEmpty(), null)
            is ApiResult.Error -> hasil
        }

    /** Stok produk berubah, jadi daftar produk, form produk, dan Beranda ikut dimuat ulang. */
    suspend fun isi(idProduk: Int, input: StokMasukInput): ApiResult<HasilIsiStok> =
        safeApiCall { api.isi(idProduk, input) }.notifying(changes)
}
