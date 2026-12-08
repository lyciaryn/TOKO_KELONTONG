package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

data class ProdukLaris(
    @SerializedName("nama_produk") val nama: String = "",
    val satuan: String = "",
    val qty: Double = 0.0,
)

data class ReportSummary(
    val dari: String = "",
    val sampai: String = "",
    val omzet: Double = 0.0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    val laba: Double = 0.0,
    @SerializedName("per_metode") val perMetode: List<MetodeBayar> = emptyList(),
    @SerializedName("produk_terlaris") val produkTerlaris: List<ProdukTerlaris> = emptyList(),
    val transaksi: List<ReportTransaction> = emptyList(),
)

data class ReportTransaction(
    @SerializedName("no_transaksi") val nomor: String = "",
    val waktu: String = "",
    val kasir: String = "",
    val total: Double = 0.0,
)

data class MetodeBayar(
    @SerializedName("metode_bayar") val metode: String = "",
    val jumlah: Int = 0,
    val total: Double = 0.0,
)

data class ProdukTerlaris(
    @SerializedName("nama_produk") val nama: String = "",
    val qty: Double = 0.0,
    val total: Double = 0.0,
)

data class ImportResult(
    val berhasil: Int = 0,
    val gagal: Int = 0,
    @SerializedName("baris_gagal") val barisGagal: List<ImportRowError> = emptyList(),
    @SerializedName("produk_baru") val produkBaru: List<ImportedProduct> = emptyList(),
)

data class ImportedProduct(
    @SerializedName("nama_produk") val nama: String = "",
    @SerializedName("harga_jual") val hargaJual: Double = 0.0,
    @SerializedName("harga_beli") val hargaBeli: Double = 0.0,
    /** true kalau harga beli dihitung dari harga_beli_kemasan ÷ isi_kemasan. */
    @SerializedName("dari_kemasan") val dariKemasan: Boolean = false,
)

data class ImportRowError(
    val baris: Int = 0,
    val nama: String = "",
    val alasan: String = "",
)
