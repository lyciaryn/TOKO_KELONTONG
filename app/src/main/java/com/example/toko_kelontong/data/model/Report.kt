package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class ReportSummary(
    @SerializedName("omzet_harian") val omzetHarian: Double = 0.0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("stok_menipis") val stokMenipis: List<Product> = emptyList(),
)

data class ImportResult(
    val berhasil: Int = 0,
    val gagal: Int = 0,
    val errors: List<ImportRowError> = emptyList(),
)

data class ImportRowError(
    val baris: Int = 0,
    val alasan: String = "",
)
