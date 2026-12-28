package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/** Respons GET /api/transaksi untuk layar Riwayat. */
data class HistoryPage(
    val data: List<HistoryRow> = emptyList(),
    val meta: PageMeta = PageMeta(),
    val ringkasan: HistorySummary = HistorySummary(),
)

/** Satu baris riwayat: nomor, jam, jumlah item, kasir, total, metode. */
data class HistoryRow(
    @SerializedName("id_transaksi") val id: Int = 0,
    @SerializedName("no_transaksi") val nomor: String = "",
    /** ISO-8601, mis. "2026-12-05T14:03:00+07:00". Dipakai juga untuk mengelompokkan per hari. */
    val waktu: String = "",
    val total: Double = 0.0,
    @SerializedName("metode_bayar") val metodeBayar: String = "tunai",
    @SerializedName("nama_qris") val namaQris: String? = null,
    @SerializedName("jumlah_item") val jumlahItem: Double = 0.0,
    val kasir: HistoryCashier = HistoryCashier(),
)

data class HistoryCashier(
    @SerializedName("id_pengguna") val id: Int = 0,
    val nama: String = "",
)

/** Strip "Transaksi" dan "Total penjualan": dihitung server untuk seluruh periode, bukan per halaman. */
data class HistorySummary(
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("total_penjualan") val totalPenjualan: Double = 0.0,
    @SerializedName("jumlah_item") val jumlahItem: Double = 0.0,
    /** Total per tanggal ("yyyy-MM-dd" -> total), untuk judul grup "Hari ini · Rp137.000". */
    @SerializedName("per_hari") val perHari: Map<String, Double> = emptyMap(),
)

/** Nilai query `rentang`, sama dengan segmented control "Hari ini / 7 hari / 30 hari". */
enum class HistoryRange(val query: String, val label: String) {
    TODAY("hari_ini", "Hari ini"),
    WEEK("7_hari", "7 hari"),
    MONTH("30_hari", "30 hari"),
}
