package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/** Respons GET /api/dashboard (khusus pemilik). Angka omzet, transaksi, laba, item = hari ini. */
data class Dashboard(
    @SerializedName("nama_toko") val namaToko: String? = null,
    val omzet: Double = 0.0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    val laba: Double = 0.0,
    @SerializedName("item_terjual") val itemTerjual: Double = 0.0,
    /** Omzet kemarin dari jam 00:00 sampai jam sekarang, untuk "dibanding kemarin di jam yang sama". */
    @SerializedName("omzet_kemarin") val omzetKemarin: Double = 0.0,
    /** 30 hari, urut dari yang paling lama; elemen terakhir = hari ini. */
    val grafik: List<OmzetHarian> = emptyList(),
    @SerializedName("terlaris_7_hari") val terlaris7Hari: List<ProdukLaris> = emptyList(),
    @SerializedName("stok_menipis") val stokMenipis: List<Product> = emptyList(),
    /** Bukan bagian dari /dashboard: diisi HomeRepository dari /toko/status. Null kalau gagal dimuat. */
    val status: StatusToko? = null,
    /** Juga bukan dari /dashboard: diisi dari /tutup-kas/hari-ini untuk kartu "Tutup kas hari ini". */
    val tutupKas: TutupKasHariIni? = null,
)

data class OmzetHarian(
    /** "yyyy-MM-dd" */
    val tanggal: String = "",
    val omzet: Double = 0.0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
)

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
)

data class ImportRowError(
    val baris: Int = 0,
    val nama: String = "",
    val alasan: String = "",
)
