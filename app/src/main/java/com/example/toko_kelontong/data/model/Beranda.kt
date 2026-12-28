package com.example.toko_kelontong.data.model

import com.google.gson.annotations.SerializedName

/**
 * Respons GET /api/beranda untuk satu rentang waktu. Dipakai Beranda pemilik dan kasir;
 * kasir hanya mendapat angka transaksinya sendiri, dan field khusus pemilik dibiarkan kosong.
 */
data class Beranda(
    @SerializedName("nama_toko") val namaToko: String? = null,
    val rentang: String = "hari_ini",
    /** Siap tampil, mis. "Hari ini", "7 hari terakhir", "1 Des – 7 Des". */
    val label: String = "",
    @SerializedName("jumlah_hari") val jumlahHari: Int = 1,
    val omzet: Double = 0.0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("item_terjual") val itemTerjual: Double = 0.0,
    @SerializedName("rata_rata_transaksi") val rataRataTransaksi: Double = 0.0,
    @SerializedName("rata_rata_harian") val rataRataHarian: Double = 0.0,
    /** Hanya pemilik. */
    val laba: Double? = null,
    val pembanding: Pembanding = Pembanding(),
    val grafik: Grafik = Grafik(),
    @SerializedName("per_metode") val perMetode: List<MetodeBeranda> = emptyList(),
    val terlaris: List<ProdukLaris> = emptyList(),
    @SerializedName("transaksi_terbaru") val transaksiTerbaru: List<HistoryRow> = emptyList(),
    @SerializedName("jumlah_stok_menipis") val jumlahStokMenipis: Int = 0,
    /** Hanya pemilik. */
    @SerializedName("per_kasir") val perKasir: List<PenjualanKasir> = emptyList(),
    /** Hanya pemilik. */
    @SerializedName("stok_menipis") val stokMenipis: List<Product> = emptyList(),
    /** Hanya pemilik: kedaluwarsa dalam 30 hari, termasuk yang sudah lewat. */
    @SerializedName("segera_kedaluwarsa") val segeraKedaluwarsa: List<Product> = emptyList(),
    /** Bukan dari /beranda: diisi HomeRepository dari /toko/status. */
    val status: StatusToko? = null,
    /** Bukan dari /beranda: diisi dari /tutup-kas/hari-ini. */
    val tutupKas: TutupKasHariIni? = null,
    /** Bukan dari /beranda: jumlah notifikasi belum dibaca untuk lonceng di header. */
    val belumDibaca: Int = 0,
)

data class Pembanding(
    /** Mis. "kemarin di jam yang sama", "7 hari sebelumnya". */
    val label: String = "",
    val omzet: Double = 0.0,
    /** Null kalau periode sebelumnya tidak ada penjualan. */
    val persen: Int? = null,
)

data class Grafik(
    /** "jam" untuk rentang satu hari, "hari" untuk rentang lebih panjang. */
    val per: String = "hari",
    val titik: List<TitikGrafik> = emptyList(),
)

data class TitikGrafik(
    /** ISO-8601, awal jam atau awal hari. */
    val mulai: String = "",
    val omzet: Double = 0.0,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
)

data class MetodeBeranda(
    /** tunai, transfer, atau qris. Server selalu mengirim ketiganya. */
    val metode: String = "",
    val total: Double = 0.0,
    val jumlah: Int = 0,
)

data class PenjualanKasir(
    @SerializedName("id_pengguna") val id: Int = 0,
    val nama: String = "",
    val total: Double = 0.0,
    val jumlah: Int = 0,
)

/** Chip rentang di Beranda. [dari] dan [sampai] ("yyyy-MM-dd") hanya untuk kustom. */
data class RentangBeranda(val kunci: String = HARI_INI, val dari: String? = null, val sampai: String? = null) {
    companion object {
        const val HARI_INI = "hari_ini"
        const val KUSTOM = "kustom"

        /** Urutan chip sama dengan prototype. */
        val PILIHAN = listOf(
            HARI_INI to "Hari ini",
            "kemarin" to "Kemarin",
            "7_hari" to "7 hari",
            "30_hari" to "30 hari",
            "bulan_ini" to "Bulan ini",
            KUSTOM to "Kustom",
        )
    }
}
